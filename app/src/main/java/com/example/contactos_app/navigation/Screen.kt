package com.example.contactos_app.navigation

sealed class Screen(val route: String) {
    object ContactList : Screen("contact_list")
    object ContactDetail : Screen("contact_detail/{contactId}") {
        fun createRoute(contactId: Int) = "contact_detail/$contactId"
    }
    object ContactForm : Screen("contact_form?contactId={contactId}") {
        fun createRoute(contactId: Int? = null) =
            if (contactId != null) "contact_form?contactId=$contactId" else "contact_form"
    }
}
