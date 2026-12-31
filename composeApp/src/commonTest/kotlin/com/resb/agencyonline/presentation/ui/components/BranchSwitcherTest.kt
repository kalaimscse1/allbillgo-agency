package com.resb.agencyonline.presentation.ui.components

import com.resb.agencyonline.data.models.BranchResponse
import kotlin.test.Test
import kotlin.test.assertEquals

class BranchSwitcherTest {
    @Test
    fun addsMasterCompanyAndRemovesDuplicateBranches() {
        val options = buildBranchOptions(
            branches = listOf(
                BranchResponse("BR-1", "Branch one"),
                BranchResponse("BR-1", "Duplicate"),
            ),
            companyMasterCode = "MASTER",
            companyName = "Main company",
        )

        assertEquals(
            listOf(
                BranchResponse("MASTER", "Main company"),
                BranchResponse("BR-1", "Branch one"),
            ),
            options,
        )
    }

    @Test
    fun keepsExistingMasterLabelAndDoesNotDuplicateMaster() {
        val options = buildBranchOptions(
            branches = listOf(
                BranchResponse("MASTER", "Master label"),
                BranchResponse("BR-1", "Branch one"),
            ),
            companyMasterCode = "MASTER",
            companyName = "Ignored label",
        )

        assertEquals(
            listOf(
                BranchResponse("MASTER", "Master label"),
                BranchResponse("BR-1", "Branch one"),
            ),
            options,
        )
    }
}
