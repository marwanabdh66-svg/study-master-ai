#!/usr/bin/env python3
"""Fetch and independently fingerprint the pinned HuBMAP heart GLB candidate.

This script does not register the model in the app. Its output SHA-256 must be
reviewed and copied into a curator-approved manifest only after the exact book
edition and PDF page index have also been verified.
"""
from __future__ import annotations

import argparse
import hashlib
import json
import struct
import sys
import tempfile
import urllib.request
from pathlib import Path

SOURCE_URL = (
    "https://raw.githubusercontent.com/hubmapconsortium/ccf-releases/"
    "14f750411f15960878b96e1c7d8e5c2402d674d9/"
    "v1.2/models/VH_M_Heart.glb"
)
EXPECTED_SIZE = 4_071_500
EXPECTED_SHA256 = "b1237e7e765178e9357fd2ea7ccf19d55d0bf9ca55e187886635febe28244c70"
RIGHTS_URL = "https://humanatlas.io/3d-reference-library"
LICENSE_URL = "https://creativecommons.org/licenses/by/4.0/"
ATTRIBUTION = (
    "Human Reference Atlas / HuBMAP CCF 3D Reference Object Library, "
    "release v1.2; CC BY 4.0."
)


def read_glb(path: Path) -> dict[str, object]:
    size = path.stat().st_size
    with path.open("rb") as stream:
        header = stream.read(12)
        if len(header) != 12:
            raise ValueError("GLB header is truncated")
        magic, version, declared_size = struct.unpack("<4sII", header)
        if magic != b"glTF" or version != 2 or declared_size != size:
            raise ValueError("GLB v2 header or declared file size is invalid")

        chunk_header = stream.read(8)
        if len(chunk_header) != 8:
            raise ValueError("GLB JSON chunk header is truncated")
        json_length, json_type = struct.unpack("<II", chunk_header)
        if json_type != 0x4E4F534A or json_length <= 0 or json_length % 4:
            raise ValueError("GLB JSON chunk type/length is invalid")
        document = json.loads(stream.read(json_length).decode("utf-8").rstrip(" \x00"))
        if document.get("asset", {}).get("version") != "2.0":
            raise ValueError("GLB asset.version is not 2.0")

        buffers = document.get("buffers", [])
        if buffers:
            chunk_header = stream.read(8)
            if len(chunk_header) != 8:
                raise ValueError("GLB BIN chunk header is truncated")
            binary_length, binary_type = struct.unpack("<II", chunk_header)
            if binary_type != 0x004E4942 or binary_length % 4:
                raise ValueError("GLB BIN chunk type/length is invalid")
            if stream.tell() + binary_length != size:
                raise ValueError("GLB BIN chunk does not end at the file boundary")
            buffer_length = int(buffers[0]["byteLength"])
            if buffer_length > binary_length or binary_length - buffer_length > 3:
                raise ValueError("GLB buffer length/padding is invalid")
        elif stream.tell() != size:
            raise ValueError("Unexpected data after GLB JSON chunk")

    return {
        "sizeBytes": size,
        "glbVersion": version,
        "assetVersion": document["asset"]["version"],
        "meshCount": len(document.get("meshes", [])),
        "nodeCount": len(document.get("nodes", [])),
    }


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--output", type=Path, help="Optional path to keep the downloaded GLB")
    args = parser.parse_args()

    digest = hashlib.sha256()
    with tempfile.NamedTemporaryFile(prefix="hubmap-heart-", suffix=".glb", delete=False) as tmp:
        temp_path = Path(tmp.name)
        request = urllib.request.Request(
            SOURCE_URL,
            headers={"User-Agent": "STUDY-MASTER-AI-asset-verifier/1.0"},
        )
        try:
            with urllib.request.urlopen(request, timeout=60) as response:
                if response.status != 200:
                    raise ValueError(f"Unexpected HTTP status: {response.status}")
                while True:
                    block = response.read(64 * 1024)
                    if not block:
                        break
                    tmp.write(block)
                    digest.update(block)
        except Exception:
            temp_path.unlink(missing_ok=True)
            raise

    try:
        metadata = read_glb(temp_path)
        if metadata["sizeBytes"] != EXPECTED_SIZE:
            raise ValueError(
                f"Expected {EXPECTED_SIZE} bytes from the pinned repository, "
                f"received {metadata['sizeBytes']}"
            )
        actual_sha256 = digest.hexdigest()
        if actual_sha256 != EXPECTED_SHA256:
            raise ValueError(
                f"SHA-256 mismatch: expected {EXPECTED_SHA256}, received {actual_sha256}"
            )
        result = {
            "sourceUrl": SOURCE_URL,
            "sha256": actual_sha256,
            "mimeType": "model/gltf-binary",
            "rightsStatus": "redistribution_allowed",
            "rightsEvidenceUrl": RIGHTS_URL,
            "licenseUrl": LICENSE_URL,
            "attribution": ATTRIBUTION,
            **metadata,
        }
        print(json.dumps(result, ensure_ascii=False, indent=2))
        if args.output:
            args.output.parent.mkdir(parents=True, exist_ok=True)
            temp_path.replace(args.output)
            print(f"Verified model saved to: {args.output}", file=sys.stderr)
        else:
            temp_path.unlink(missing_ok=True)
        return 0
    except Exception:
        temp_path.unlink(missing_ok=True)
        raise


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except Exception as error:
        print(f"Verification failed: {error}", file=sys.stderr)
        raise SystemExit(1)
