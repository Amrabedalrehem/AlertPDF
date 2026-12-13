package com.reading.alertpdf.feature.library.presentation.library

import androidx.annotation.StringRes
import com.reading.alertpdf.R
import com.reading.alertpdf.feature.library.domain.model.AddBookError

@StringRes
internal fun AddBookError.toMessageRes(): Int = when (this) {
    AddBookError.UnreadableFile -> R.string.library_add_error_unreadable
    AddBookError.PasswordProtected -> R.string.library_add_error_password
    AddBookError.StorageFull -> R.string.library_add_error_storage
    AddBookError.Unknown -> R.string.library_add_error_unknown
}