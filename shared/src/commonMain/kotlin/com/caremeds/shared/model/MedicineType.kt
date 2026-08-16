package com.caremeds.shared.model

/**
 * Represents the physical form/type of medication.
 * Drives senior-friendly iconography across Phone, Widget, and Wear OS alert screens.
 */
enum class MedicineType(val displayName: String) {
    TABLET("Tablet"),
    CAPSULE("Capsule"),
    LIQUID("Liquid"),
    OINTMENT("Ointment / Cream"),
    INJECTION("Injection"),
    INHALER("Inhaler"),
    DROPS("Eye / Ear Drops"),
    OTHER("Other")
}
