package com.roomieo.app.core.data.repository

import com.roomieo.app.core.model.VerificationInfo
import com.roomieo.app.core.model.VerificationStatus
import com.roomieo.app.core.model.VerificationType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate

interface VerificationRepository {
    val verificationInfo: StateFlow<VerificationInfo>
    suspend fun submitCollegeId(institutionName: String, documentName: String): Result<VerificationInfo>
    suspend fun submitWorkEmail(workEmail: String): Result<VerificationInfo>
    suspend fun submitLinkedIn(linkedInUrl: String): Result<VerificationInfo>
}

class MockVerificationRepository : VerificationRepository {

    private val _verificationInfo = MutableStateFlow(VerificationInfo())
    override val verificationInfo: StateFlow<VerificationInfo> = _verificationInfo.asStateFlow()

    companion object {
        val instance: MockVerificationRepository by lazy { MockVerificationRepository() }
    }

    override suspend fun submitCollegeId(
        institutionName: String,
        documentName: String
    ): Result<VerificationInfo> {
        val updated = VerificationInfo(
            method = VerificationType.COLLEGE_ID,
            status = VerificationStatus.UNDER_REVIEW,
            institutionName = institutionName,
            documentPlaceholder = documentName,
            lastUpdated = LocalDate.now()
        )
        _verificationInfo.value = updated
        return Result.success(updated)
    }

    override suspend fun submitWorkEmail(workEmail: String): Result<VerificationInfo> {
        val updated = VerificationInfo(
            method = VerificationType.WORK_EMAIL,
            status = VerificationStatus.VERIFIED, // Work email can be mock verified instantly
            workEmail = workEmail,
            lastUpdated = LocalDate.now()
        )
        _verificationInfo.value = updated
        return Result.success(updated)
    }

    override suspend fun submitLinkedIn(linkedInUrl: String): Result<VerificationInfo> {
        val updated = VerificationInfo(
            method = VerificationType.LINKEDIN,
            status = VerificationStatus.UNDER_REVIEW,
            linkedInUrl = linkedInUrl,
            lastUpdated = LocalDate.now()
        )
        _verificationInfo.value = updated
        return Result.success(updated)
    }
}
