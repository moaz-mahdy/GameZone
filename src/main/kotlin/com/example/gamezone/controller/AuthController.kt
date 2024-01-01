package com.example.gamezone.controller

import com.example.gamezone.dto.RegisterDto
import com.example.gamezone.exaptions.EmailAlreadyExistsException
import com.example.gamezone.exaptions.EmailAlreadyExistsExceptionDataIntegrity
import com.example.gamezone.exaptions.GlobalException
import com.example.gamezone.exaptions.UsernameAlreadyExistsException
import com.example.gamezone.exaptions.response.ApiResponseMessages
import com.example.gamezone.services.UserServices
import com.example.gamezone.services.apidevelopers.ApiDeveloperAuthService
import com.example.gamezone.services.gamedevelopers.GameDeveloperAuthService
import com.example.gamezone.services.players.PlayerAuthService
import com.example.gamezone.utils.errorResponse
import com.example.gamezone.utils.isValidEmail
import com.example.gamezone.utils.isValidPassword
import com.example.gamezone.utils.successResponse
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api")
class AuthController @Autowired constructor(
    private val userServices: UserServices,
    private val apiDeveloperAuthService: ApiDeveloperAuthService,
    private val gameDeveloperAuthService: GameDeveloperAuthService,
    private val playerAuthService: PlayerAuthService
) {

    @PostMapping("/register")
    fun register(@RequestBody body: RegisterDto): Any {

        // check if username is null or blank
        if (body.username.isNullOrBlank()) {
            return errorResponse<Any>(ApiResponseMessages.USERNAME_REQUIRED, HttpStatus.BAD_REQUEST)
        }

        // check if password is null or blank or not valid password
        if (body.password.isNullOrBlank()) {
            return errorResponse<Any>(ApiResponseMessages.PASSWORD_REQUIRED, HttpStatus.BAD_REQUEST)
        } else if (!isValidPassword(body.password)) {
            return errorResponse<Any>(ApiResponseMessages.INVALID_PASSWORD_FORMAT, HttpStatus.BAD_REQUEST)
        }

        // check if user type is null
        if (body.userType == null) {
            return errorResponse<Any>(ApiResponseMessages.USER_TYPE_REQUIRED, HttpStatus.BAD_REQUEST)
        }

        // check if email is null or blank or not valid email
        if (body.email.isNullOrBlank()) {
            return errorResponse<Any>(ApiResponseMessages.EMAIL_REQUIRED, HttpStatus.BAD_REQUEST)
        } else if (!isValidEmail(body.email)) {
            return errorResponse<Any>(ApiResponseMessages.INVALID_EMAIL_FORMAT, HttpStatus.BAD_REQUEST)
        }

        val password = BCryptPasswordEncoder().encode(body.password)

        try {
            userServices.register(
                userType = body.userType,
                userName = body.username,
                email = body.email,
                password = password
            )
            return successResponse(body.email)
        } catch (e: UsernameAlreadyExistsException) {
            return errorResponse<Any>(ApiResponseMessages.USERNAME_ALREADY_EXISTS, HttpStatus.CONFLICT)
        } catch (e: EmailAlreadyExistsException) {
            return errorResponse<Any>(ApiResponseMessages.EMAIL_ALREADY_REGISTERED, HttpStatus.CONFLICT)
        } catch (e: EmailAlreadyExistsExceptionDataIntegrity) {
            return if (e.message?.contains("unique index 'UK_mmvsaa658iag0w1uqb112du6k'") == true) {
                errorResponse<Any>(ApiResponseMessages.EMAIL_ALREADY_REGISTERED, HttpStatus.CONFLICT)
            } else {
                errorResponse(
                    "${ApiResponseMessages.INTERNAL_SERVER_ERROR}: ${e.message}",
                    HttpStatus.INTERNAL_SERVER_ERROR
                )
            }
        } catch (e: GlobalException) {
            errorResponse<Any>(
                "${ApiResponseMessages.INTERNAL_SERVER_ERROR}: ${e.message}",
                HttpStatus.INTERNAL_SERVER_ERROR
            )
        }
        return errorResponse<Any>(ApiResponseMessages.INTERNAL_SERVER_ERROR, HttpStatus.INTERNAL_SERVER_ERROR)
    }
}