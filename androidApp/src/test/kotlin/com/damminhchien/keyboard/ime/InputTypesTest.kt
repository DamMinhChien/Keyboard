package com.damminhchien.keyboard.ime

import android.text.InputType
import kotlin.test.Test
import kotlin.test.assertEquals

class InputTypesTest {
    private val text = InputType.TYPE_CLASS_TEXT

    @Test fun plainText_allowsComposition() = assertEquals(true, isTextInputWithComposition(text))

    @Test fun multiLineText_allowsComposition() =
        assertEquals(true, isTextInputWithComposition(text or InputType.TYPE_TEXT_FLAG_MULTI_LINE))

    @Test fun noSuggestionsFlag_stillAllowsComposition() =
        assertEquals(true, isTextInputWithComposition(text or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS))

    @Test fun password_blocksComposition() =
        assertEquals(false, isTextInputWithComposition(text or InputType.TYPE_TEXT_VARIATION_PASSWORD))

    @Test fun visiblePassword_blocksComposition() =
        assertEquals(false, isTextInputWithComposition(text or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD))

    @Test fun webPassword_blocksComposition() =
        assertEquals(false, isTextInputWithComposition(text or InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD))

    @Test fun email_blocksComposition() =
        assertEquals(false, isTextInputWithComposition(text or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS))

    @Test fun uri_allowsComposition() =
        assertEquals(true, isTextInputWithComposition(text or InputType.TYPE_TEXT_VARIATION_URI))

    @Test fun flagsOnlyWithoutClass_allowsComposition() =
        assertEquals(true, isTextInputWithComposition(InputType.TYPE_TEXT_FLAG_MULTI_LINE))

    @Test fun number_blocksComposition() = assertEquals(false, isTextInputWithComposition(InputType.TYPE_CLASS_NUMBER))

    @Test fun phone_blocksComposition() = assertEquals(false, isTextInputWithComposition(InputType.TYPE_CLASS_PHONE))

    @Test fun nullType_blocksComposition() = assertEquals(false, isTextInputWithComposition(InputType.TYPE_NULL))
}
