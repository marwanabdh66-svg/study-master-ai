package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ObjMeshImporterTest {
    @Test
    fun importsPolygonFacesAndDeduplicatesEdges() {
        val source = """
            # educational cube sample
            v -1 -1 -1
            v 1 -1 -1
            v 1 1 -1
            v -1 1 -1
            v -1 -1 1
            v 1 -1 1
            v 1 1 1
            v -1 1 1
            f 1 2 3 4
            f 5 6 7 8
            f 1 5 8 4
            f 2 6 7 3
            f 1 2 6 5
            f 4 3 7 8
        """.trimIndent()
        val mesh = ObjMeshImporter.parse(source)
        assertNotNull(mesh)
        assertTrue(mesh!!.isValid())
        assertEquals(8, mesh.vertices.size)
        assertEquals(12, mesh.edges.size)
        assertEquals(12, mesh.triangles.size)
    }

    @Test
    fun supportsNegativeFaceIndicesAndTextureCoordinateSuffixes() {
        val source = """
            v 0 0 0
            v 1 0 0
            v 1 1 0
            v 0 1 0
            f -4/1/1 -3/2/1 -2/3/1 -1/4/1
        """.trimIndent()
        val mesh = ObjMeshImporter.parse(source)
        assertNotNull(mesh)
        assertEquals(4, mesh!!.edges.size)
        assertEquals(2, mesh.triangles.size)
    }

    @Test
    fun triangulatesConcavePolygonWithoutFillingItsIndentation() {
        val source = """
            v 0 0 0
            v 2 0 0
            v 2 2 0
            v 1 1 0
            v 0 2 0
            f 1 2 3 4 5
        """.trimIndent()
        val mesh = ObjMeshImporter.parse(source)
        assertNotNull(mesh)
        assertEquals(3, mesh!!.triangles.size)
        assertEquals(5, mesh.edges.size)
        val area = mesh.triangles.sumOf { triangle ->
            val a = mesh.vertices[triangle.a]
            val b = mesh.vertices[triangle.b]
            val c = mesh.vertices[triangle.c]
            kotlin.math.abs(
                (b.x.toDouble() - a.x.toDouble()) * (c.y.toDouble() - a.y.toDouble()) -
                    (b.y.toDouble() - a.y.toDouble()) * (c.x.toDouble() - a.x.toDouble())
            ) / 2.0
        }
        assertEquals(3.0, area, 1e-5)
    }

    @Test
    fun rejectsMalformedFacesNonFiniteVerticesAndOversizedInput() {
        assertNull(ObjMeshImporter.parse("v 0 0 0\nv 1 0 0\nv 0 1 0\nv 0 0 1\nf 1 2 9"))
        assertNull(ObjMeshImporter.parse("v NaN 0 0\nv 1 0 0\nv 0 1 0\nv 0 0 1\nf 1 2 3 4"))
        assertNull(ObjMeshImporter.parse("x".repeat(8_000_001)))
        assertFalse(ObjMeshImporter.parse("v 0 0 0")?.isValid() ?: false)
    }

    @Test
    fun preservesNamedObjGroupsAsSelectableMeshParts() {
        val source = """
            o Upper_Case
            v 0 0 0
            v 1 0 0
            v 1 1 0
            v 0 1 0
            v 0 0 1
            f 1 2 3
            g Side_Face
            f 1 3 4
            f 1 4 5
        """.trimIndent()
        val mesh = ObjMeshImporter.parse(source)
        assertNotNull(mesh)
        assertEquals(2, mesh!!.parts.size)
        assertEquals("Upper_Case", mesh.parts[0].displayName)
        assertEquals(listOf(0, 1, 2), mesh.parts[0].triangleIndices)
        assertEquals("Side_Face", mesh.parts[1].displayName)
        assertEquals(listOf(1, 2), mesh.parts[1].triangleIndices)
        assertTrue(mesh.parts.all { it.explanation.contains("لم يتضمن الملف شرحاً") })
    }


    @Test
    fun assignsFacesToEveryNamedObjGroup() {
        val source = """
            v 0 0 0
            v 1 0 0
            v 1 1 0
            v 0 1 0
            v 0 0 1
            g Front Left
            f 1 2 3
            f 1 3 4
            g Rear
            f 1 4 5
        """.trimIndent()
        val mesh = ObjMeshImporter.parse(source)
        assertNotNull(mesh)
        assertEquals(3, mesh!!.parts.size)
        assertEquals("Front", mesh.parts[0].displayName)
        assertEquals(listOf(0, 1), mesh.parts[0].triangleIndices)
        assertEquals("Left", mesh.parts[1].displayName)
        assertEquals(listOf(0, 1), mesh.parts[1].triangleIndices)
        assertEquals("Rear", mesh.parts[2].displayName)
        assertEquals(listOf(2), mesh.parts[2].triangleIndices)
    }

    @Test
    fun objectMembershipContinuesWhenGroupMembershipChangesOrClears() {
        val source = """
            o Whole_Model
            v 0 0 0
            v 1 0 0
            v 1 1 0
            v 0 1 0
            v 0 0 1
            g Front Side
            f 1 2 3
            g
            f 1 3 4
        """.trimIndent()
        val mesh = ObjMeshImporter.parse(source)
        assertNotNull(mesh)
        assertEquals(3, mesh!!.parts.size)
        assertEquals("Whole_Model", mesh.parts[0].displayName)
        assertEquals(listOf(0, 1), mesh.parts[0].triangleIndices)
        assertEquals("Front", mesh.parts[1].displayName)
        assertEquals(listOf(0), mesh.parts[1].triangleIndices)
        assertEquals("Side", mesh.parts[2].displayName)
        assertEquals(listOf(0), mesh.parts[2].triangleIndices)
    }

    @Test
    fun objectDeclarationsCreateSeparateSelectableParts() {
        val source = """
            v 0 0 0
            v 1 0 0
            v 1 1 0
            v 0 1 0
            v 0 0 1
            o First_Object
            f 1 2 3
            o Second_Object
            f 1 3 4
        """.trimIndent()
        val mesh = ObjMeshImporter.parse(source)
        assertNotNull(mesh)
        assertEquals(2, mesh!!.parts.size)
        assertEquals("First_Object", mesh.parts[0].displayName)
        assertEquals(listOf(0), mesh.parts[0].triangleIndices)
        assertEquals("Second_Object", mesh.parts[1].displayName)
        assertEquals(listOf(1), mesh.parts[1].triangleIndices)
    }

    @Test
    fun keepsLongObjNamesDistinctWhenTheirFirst120CharactersMatch() {
        val prefix = "P".repeat(120)
        val firstName = prefix + "-front"
        val secondName = prefix + "-back"
        val source = """
            v 0 0 0
            v 1 0 0
            v 1 1 0
            v 0 1 0
            v 0 0 1
            o $firstName
            f 1 2 3
            o $secondName
            f 1 3 4
        """.trimIndent()
        val mesh = ObjMeshImporter.parse(source)
        assertNotNull(mesh)
        assertEquals(2, mesh!!.parts.size)
        assertEquals(listOf(0), mesh.parts[0].triangleIndices)
        assertEquals(listOf(1), mesh.parts[1].triangleIndices)
        assertTrue(mesh.parts[0].displayName != mesh.parts[1].displayName)
        assertTrue(mesh.parts.all { it.displayName.length <= 120 })
    }

    @Test
    fun rejectsGroupDeclarationsWithTooManyDistinctNames() {
        val groupNames = (1..501).joinToString(" ") { "group-$it" }
        val source = """
            v 0 0 0
            v 1 0 0
            v 1 1 0
            v 0 1 0
            v 0 0 1
            g $groupNames
            f 1 2 3
        """.trimIndent()
        assertNull(ObjMeshImporter.parse(source))
    }

    @Test
    fun boundsImportedPartNamesToKeepPublishedMeshValid() {
        val longName = "A".repeat(3000)
        val source = """
            v 0 0 0
            v 1 0 0
            v 1 1 0
            v 0 1 0
            v 0 0 1
            o $longName
            f 1 2 3
        """.trimIndent()
        val mesh = ObjMeshImporter.parse(source)
        assertNotNull(mesh)
        assertTrue(mesh!!.isValid())
        assertEquals(120, mesh.parts.single().displayName.length)
        assertTrue(mesh.parts.single().explanation.length <= 2000)
    }


    @Test
    fun rejectsTooManyDistinctObjectNamesEvenWhenTheyHaveNoFaces() {
        val vertices = """
            v 0 0 0
            v 1 0 0
            v 1 1 0
            v 0 1 0
        """.trimIndent()
        val declarations = (1..501).joinToString("\\n") { "o object-$it" }
        assertNull(ObjMeshImporter.parse("$vertices\\n$declarations"))
    }

    @Test
    fun permitsRepeatedObjDeclarationsWithoutCountingTheSameNameTwice() {
        val source = """
            v 0 0 0
            v 1 0 0
            v 1 1 0
            v 0 1 0
            v 0 0 1
            o Reused_Object
            f 1 2 3
            o Reused_Object
            f 1 3 4
        """.trimIndent()
        val mesh = ObjMeshImporter.parse(source)
        assertNotNull(mesh)
        assertEquals(1, mesh!!.parts.size)
        assertEquals(listOf(0, 1), mesh.parts.single().triangleIndices)
    }

}
