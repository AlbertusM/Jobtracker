package com.jobtracker.data.local.entity

enum class ApplicationStage(val displayName: String) {
    APPLIED("Applied"),
    FOLLOW_UP_SENT("Follow-Up Sent"),
    CALLBACK("Callback"),
    INTERVIEW("Interview"),
    OFFER("Offer"),
    CLOSED("Closed")
}