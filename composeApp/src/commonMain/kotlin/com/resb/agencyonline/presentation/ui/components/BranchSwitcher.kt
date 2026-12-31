package com.resb.agencyonline.presentation.ui.components

import com.resb.agencyonline.data.models.BranchResponse

internal fun buildBranchOptions(
    branches: List<BranchResponse>,
    companyMasterCode: String,
    companyName: String?,
): List<BranchResponse> {
    val options = mutableListOf<BranchResponse>()
    branches.forEach { branch ->
        if (options.none { it.branch_code == branch.branch_code }) {
            options.add(branch)
        }
    }
    if (companyMasterCode.isNotBlank() && options.none { it.branch_code == companyMasterCode }) {
        options.add(
            0,
            BranchResponse(
                branch_code = companyMasterCode,
                company_name = companyName ?: companyMasterCode,
            ),
        )
    }
    return options
}
