package com.jobtracker.domain

import com.jobtracker.data.local.entity.JobApplicationEntity

object FollowUpTemplateBuilder {
    fun buildMessage(application: JobApplicationEntity): String {
        val viewedClause = if (application.viewedAt != null) {
            " after seeing my application was reviewed"
        } else {
            ""
        }
        return "Hi ${application.companyName} team, I wanted to follow up on my application for the ${application.roleTitle} role$viewedClause. I remain very interested in the opportunity and would welcome the chance to share how my background aligns with your team. Thank you for your time and consideration."
    }
}