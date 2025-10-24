package com.victor.keystone.service

import com.victor.keystone.exception.InvalidCredentialsException
import com.victor.keystone.exception.UserAlreadyExistsException
import com.victor.keystone.model.dto.AuthResponse
import com.victor.keystone.model.dto.LoginRequest
import com.victor.keystone.model.dto.SignupRequest
import com.victor.keystone.model.entity.User
import com.victor.keystone.repository.UserRepository
import jakarta.transaction.Transactional
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Service

@Service
class AuthService(
    private val userRepository: UserRepository,
    private val passwordEncoder: BCryptPasswordEncoder,
    private val jwtService: JwtService,
    private val authenticationManager: AuthenticationManager
) {

    @Transactional
    fun signup(request: SignupRequest): AuthResponse {
        if (userRepository.existsByUsername(request.username)) {
            throw UserAlreadyExistsException("Username already exists")
        }
        if (userRepository.existsByEmail(request.email)) {
            throw UserAlreadyExistsException("Email already exists")
        }
        if (userRepository.existsByPhoneNumber(request.phoneNumber)) {
            throw UserAlreadyExistsException("Phone number already exists")
        }

        val user = User(
            username = request.username,
            email = request.email,
            phoneNumber = request.phoneNumber,
            password = passwordEncoder.encode(request.password)
        )

        val savedUser = userRepository.save(user)
        val token = jwtService.generateToken(savedUser.username)

        return AuthResponse(
            token = token,
            username = savedUser.username,
            email = savedUser.email
        )
    }

    fun login(request: LoginRequest): AuthResponse {
        val user = userRepository.findByUsernameOrEmail(
            request.usernameOrEmail,
            request.usernameOrEmail
        ) ?: throw InvalidCredentialsException("Invalid username/email or password")

        authenticationManager.authenticate(
            UsernamePasswordAuthenticationToken(
                user.username,
                request.password
            )
        )

        val token = jwtService.generateToken(user.username)

        return AuthResponse(
            token = token,
            username = user.username,
            email = user.email
        )
    }
}
