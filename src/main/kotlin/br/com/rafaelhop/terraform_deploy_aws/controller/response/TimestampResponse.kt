package br.com.rafaelhop.terraform_deploy_aws.controller.response

import kotlin.time.Instant

data class TimestampResponse(
    val requestDateTime: Instant
)