package com.reading.alertpdf.feature.library.domain.model

internal sealed interface AddBookError {
    data object UnreadableFile : AddBookError
    data object PasswordProtected : AddBookError
    data object StorageFull : AddBookError
    data object Unknown : AddBookError
}