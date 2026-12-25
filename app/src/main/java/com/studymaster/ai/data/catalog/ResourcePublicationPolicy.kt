package com.studymaster.ai.data.catalog

import java.net.URI

enum class ResourceAudience { STUDENT, TEACHER, OWNER }
enum class ResourceVisibility { HIDDEN, DISCOVERY_ONLY, PRESENTABLE, DOWNLOADABLE }

data class ResourceReviewDecision(
    val visibility: ResourceVisibility,
    val reasons: List<String>
)

/**
 * Central publication gate. Presence in the catalogue never implies official status,
 * and a public link alone never grants redistribution permission.
 */
object ResourcePublicationPolicy {
    fun evaluate(resource: EducationResource, activeInstitutionId: String): ResourceReviewDecision {
        val reasons = mutableListOf<String>()
        if (!resource.academicIdentity.isValid()) reasons += "academic_identity_incomplete"
        if (activeInstitutionId.isBlank() || !resource.belongsTo(activeInstitutionId))
            reasons += "institution_scope_mismatch"
        if (resource.resourceId.isBlank() || resource.title.isBlank()) reasons += "resource_identity_missing"

        val sourceUrl = resource.sourceUrl?.trim().orEmpty()
        val sourceUri = runCatching { URI(sourceUrl) }.getOrNull()
        val sourceHost = sourceUri?.host?.lowercase()
        val secureSource = sourceUri != null &&
            sourceUri.scheme.equals("https", ignoreCase = true) &&
            !sourceHost.isNullOrBlank() &&
            sourceUri.userInfo == null &&
            sourceUri.fragment == null &&
            sourceUri.port in listOf(-1, 443) &&
            sourceHost != "localhost" &&
            !sourceHost.endsWith(".localhost") &&
            !sourceHost.endsWith(".local") &&
            !sourceHost.endsWith(".internal") && !sourceHost.matches(Regex("[0-9]{1,3}(\\.[0-9]{1,3}){3}"))
            && !sourceHost.contains(':') &&
            sourceHost.contains('.') &&
            !sourceHost.matches(Regex("[0-9]+"))
        if (!secureSource) reasons += "secure_source_missing"

        if (resource.verification == ContentVerification.REJECTED)
            return ResourceReviewDecision(ResourceVisibility.HIDDEN, reasons + "resource_rejected")

        val official = resource.canBePresentedAsOfficial() &&
            resource.verification == ContentVerification.OFFICIALLY_VERIFIED
        val inScope = reasons.none {
            it == "academic_identity_incomplete" ||
                it == "institution_scope_mismatch" ||
                it == "resource_identity_missing"
        }

        if (!inScope || !secureSource)
            return ResourceReviewDecision(ResourceVisibility.HIDDEN, reasons)

        if (!official || resource.verification == ContentVerification.OUTDATED)
            reasons += "not_currently_official"

        val canRedistribute = resource.canBeDownloadedByPlatform()
        if (!canRedistribute) reasons += "redistribution_rights_not_granted"

        val visibility = when {
            canRedistribute && official -> ResourceVisibility.DOWNLOADABLE
            official -> ResourceVisibility.PRESENTABLE
            else -> ResourceVisibility.DISCOVERY_ONLY
        }
        return ResourceReviewDecision(visibility, reasons)
    }
}
