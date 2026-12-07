package br.com.rafaelhop.terraform_deploy_aws.controller

import br.com.rafaelhop.terraform_deploy_aws.controller.response.TimestampResponse
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import kotlin.time.Clock

@RestController
class ApiController {

    @GetMapping
    fun helloAWS() : ResponseEntity<TimestampResponse> {
        return ResponseEntity.ok(TimestampResponse(Clock.System.now()))
    }
}