package com.example.atypicaltracker.ui.screens.clients

import com.example.atypicaltracker.domain.model.local.ClientModel

sealed class ClientBottomSheetState {
    data object None : ClientBottomSheetState()
    data object Add : ClientBottomSheetState()
    data class Edit(val client: ClientModel) : ClientBottomSheetState()
    data class Delete(val client: ClientModel) : ClientBottomSheetState()
}
