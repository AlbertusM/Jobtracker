package com.jobtracker.data.local.entity

enum class ApplicationSource(val displayName: String) {
    LINKEDIN("LinkedIn"),
    EMAIL("Email"),
    COMPANY_PORTAL("Company Portal"),
    JOB_BOARD("Job Board"),
    REFERRAL("Referral"),
    OTHER("Other")
}