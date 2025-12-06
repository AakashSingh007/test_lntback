package com.homefirstindia.lnt.security

import com.homefirstindia.lnt.repository.UserRepository
import com.homefirstindia.lnt.service.NonceService
import com.homefirstindia.lnt.util.*
import com.homefirstindia.lnt.util.LoggerUtils.log
import io.jsonwebtoken.ExpiredJwtException
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import jakarta.servlet.FilterChain
import jakarta.servlet.ServletException
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.apache.hc.core5.http.ContentType
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.core.AuthenticationException
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.security.web.AuthenticationEntryPoint
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter
import org.springframework.stereotype.Component
import org.springframework.stereotype.Service
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.CorsConfigurationSource
import org.springframework.web.cors.UrlBasedCorsConfigurationSource
import org.springframework.web.filter.OncePerRequestFilter
import java.io.IOException


@Configuration
@EnableWebSecurity
class SecurityConfig(
    private val legalNTechAuthentication: LegalNTechAuthentication,
    private val allowedHostFilter: AllowedHostFilter

) {

    @Autowired
    @Qualifier("customAuthenticationEntryPoint")
    var authEntryPoint: MyAuthenticationEntryPoint? = null

    @Bean
    @Throws(Exception::class)
    fun filterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .cors { it.configurationSource(corsConfigurationSource()) }
            .csrf { it.disable() }

            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            .authorizeHttpRequests {
                it.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                it.requestMatchers("/public/v1/**", "/v1/sf/**").permitAll()
                it.requestMatchers("/v1/lnt/**", "/v1/user/**").hasRole("USER")
                it.anyRequest().authenticated()
            }
            .exceptionHandling { it.authenticationEntryPoint(authEntryPoint) }
            .addFilterBefore(allowedHostFilter, BasicAuthenticationFilter::class.java)
            .addFilterBefore(legalNTechAuthentication, BasicAuthenticationFilter::class.java)

        return http.build()
    }

    @Bean
    fun corsConfigurationSource(): CorsConfigurationSource {
        val configuration = CorsConfiguration().apply {
            allowedOrigins = listOf(
//                "https://uat-vapt.homefirstindia.com",
                "http://localhost:4200"

            )
            allowedMethods = listOf("GET", "POST", "PUT", "DELETE", "OPTIONS")
            allowedHeaders = listOf(
                "Origin",
                "X-Requested-With",
                "Content-Type",
                "X-Nonce",
                "Accept",
                "Key",
                "altcha",
                "Authorization",
                "refreshToken",
                "sessionPasscode",
                "sourcePasscode"
            )
            maxAge = 3600
        }

        val source = UrlBasedCorsConfigurationSource()
        source.registerCorsConfiguration("/**", configuration)
        return source
    }
}

@Component
class AllowedHostFilter(
    private val allowedDomains: List<String> = listOf(
//        "uat-vapt.homefirstindia.com:8443",
        "localhost:8080"

    )
) : OncePerRequestFilter() {

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {

        val host = request.getHeader("Host")

        if (host != null && allowedDomains.none { host.startsWith(it) }) {
            response.setFailureResponse(
                HttpServletResponse.SC_FORBIDDEN,
                LocalResponse()
                    .setMessage("Host not allowed: $host")
                    .setError("HOST_NOT_ALLOWED")
                    .setAction("CANCEL")
            )
            return
        }

        filterChain.doFilter(request, response)
    }
}

    @Component
    class LegalNTechAuthentication(
        private val appProperty: AppProperty,
        private val userDetailServiceImpl: UserDetailServiceImpl,
        private val userRepository: UserRepository,
        private val nonceService: NonceService
    ) : OncePerRequestFilter() {

        @Throws(IOException::class, ServletException::class)
        override fun doFilterInternal(
            request: HttpServletRequest,
            response: HttpServletResponse,
            chain: FilterChain
        )
        {

            log("doFilterInternal - Path : ${request.requestURI}")

            if (request.requestURI.contains("/public/v1/")||
                request.requestURI.contains("/v1/sf/") ){
                log("doFilterInternal - ${request.requestURI}")
                chain.doFilter(request,response)
                return
            }

            val authentication = authenticate(request)

            authentication?.let {
                log("doFilterInternal - Not null, isAuthenticated  : ${it.isAuthenticated}")
            } ?: run {
                log("doFilterInternal - User authentication failed.")

                return response.setFailureResponse(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    LocalResponse()
                        .setMessage("User authentication failed.")
                        .setError(Errors.ACCESS_DENIED.value)
                        .setAction(Actions.CANCEL.value)
                )
            }

            SecurityContextHolder.getContext().authentication = authentication

            request.getRequestDispatcher(request.servletPath).forward(request, response)

        }


        @Throws(Exception::class)
        private fun authenticate(request: HttpServletRequest): UsernamePasswordAuthenticationToken? {

            log("AdminWebsiteAuthentication.authenticate - authenticating...")

            var token = request.getHeader(appProperty.jwtHeader)
            val refreshToken = request.getHeader(REFRESH_TOKEN)
            val nonceHeader = request.getHeader("X-Nonce")

            if (request.requestURI.contains("/api/nonce/")){
                token?.let {
                    if (it.startsWith("Bearer")) token = it.removePrefix("Bearer").trim()
                }

                try {

                    val user = Jwts.parserBuilder()
                        .setSigningKey(Keys.hmacShaKeyFor(appProperty.jwtSecretKey.toByteArray()))
                        .build().parseClaimsJws(token).body


                    val userDetail = userDetailServiceImpl.loadUserByUsername(user.subject)

                    when {
                        !userDetail.isEnabled -> throw UserAccessDeniedException("User ${user.subject} -> Not enabled.")
                        !userDetail.isAccountNonLocked -> throw UserAccessDeniedException("User ${user.subject} -> Account locked.")
                        !userDetail.isCredentialsNonExpired -> throw UserAccessDeniedException("User ${user.subject} -> Credentials expired.")
                        !userDetail.isAccountNonExpired -> throw UserAccessDeniedException("User ${user.subject} -> Account expired.")
                    }

                    val eUser = userRepository.findByEmailId(user.subject).orElseThrow {
                        UsernameNotFoundException("No user found for email: ${user.subject}")
                    }

                    if (eUser.refreshToken != refreshToken) {
                        val msg = "User ${user.subject} -> refresh token expired."
                        log(msg)
                        throw UserAccessDeniedException(msg)
                    }

                    // Build authorities
                    val authorities = ArrayList<SimpleGrantedAuthority>()
                    with(user["Roles"].toString().split(",")) {
                        forEach {
                            authorities.add(SimpleGrantedAuthority(it))
                        }
                    }
                    return if (user != null) {
                        UsernamePasswordAuthenticationToken(
                            user,
                            null,
                            authorities
                        )
                    } else {
                        log("AdminWebsiteAuthentication.authenticate -  User not found.")
                        null
                    }

                } catch (eje: ExpiredJwtException) {
                    log("AdminWebsiteAuthentication.authenticate - Token expired: ${eje.message}")
                } catch (ude: UserAccessDeniedException) {
                    log("AdminWebsiteAuthentication.authenticate - Access Denied: ${ude.message}")
                } catch (e: Exception) {
                    log("AdminWebsiteAuthentication.authenticate - Failed to authenticate: ${e.message}")
                    throw e
                }

                return null
            }

              if (nonceHeader.isNullOrEmpty()) {
                throw UserAccessDeniedException("Nonce missing in request")
            }

            token?.let {
                if (it.startsWith("Bearer")) token = it.removePrefix("Bearer").trim()
            }

                try {

                    val user = Jwts.parserBuilder()
                        .setSigningKey(Keys.hmacShaKeyFor(appProperty.jwtSecretKey.toByteArray()))
                        .build().parseClaimsJws(token).body

                    println("user==$user")

                val userDetail = userDetailServiceImpl.loadUserByUsername(user.subject)

                when {
                    !userDetail.isEnabled -> throw UserAccessDeniedException("User ${user.subject} -> Not enabled.")
                    !userDetail.isAccountNonLocked -> throw UserAccessDeniedException("User ${user.subject} -> Account locked.")
                    !userDetail.isCredentialsNonExpired -> throw UserAccessDeniedException("User ${user.subject} -> Credentials expired.")
                    !userDetail.isAccountNonExpired -> throw UserAccessDeniedException("User ${user.subject} -> Account expired.")
                }

                val eUser = userRepository.findByEmailId(user.subject).orElseThrow {
                    UsernameNotFoundException("No user found for email: ${user.subject}")
                }

                    if (eUser.refreshToken != refreshToken) {
                        val msg = "User ${user.subject} -> refresh token expired."
                        log(msg)
                        throw UserAccessDeniedException(msg)
                    }

                // ✅ Validate Nonce
                val nonceValid = nonceService.consumeNonce(eUser.id!!, nonceHeader)
                println("nonceValid -- $nonceValid")
                if (!nonceValid) {
                    throw NonceExpiredException("Invalid or expired nonce for user ${eUser.emailId}")
                }

                // Build authorities
                    val authorities = ArrayList<SimpleGrantedAuthority>()
                    with(user["Roles"].toString().split(",")) {
                        forEach {
                            authorities.add(SimpleGrantedAuthority(it))
                        }
                    }
                    return if (user != null) {
                        UsernamePasswordAuthenticationToken(
                            user,
                            null,
                            authorities
                        )
                    } else {
                        log("AdminWebsiteAuthentication.authenticate -  User not found.")
                        null
                    }

            } catch (eje: ExpiredJwtException) {
                log("AdminWebsiteAuthentication.authenticate - Token expired: ${eje.message}")
            } catch (ude: UserAccessDeniedException) {
                log("AdminWebsiteAuthentication.authenticate - Access Denied: ${ude.message}")
            } catch (e: Exception) {
                log("AdminWebsiteAuthentication.authenticate - Failed to authenticate: ${e.message}")
                throw e
            }

            return null
        }


    }


@Service
class UserDetailServiceImpl(
    @Autowired val userRepository: UserRepository
) : UserDetailsService {

    override fun loadUserByUsername(username: String): UserDetails {

        log("UserDetailServiceImpl.loadUserByUsername - Called. Username : $username")

        val user = userRepository.findByEmailId(username)

        val eUser = user.get()
        val authorities = ArrayList<SimpleGrantedAuthority>()

        return User(
            eUser.emailId,
            eUser.password,
            authorities
        )

    }

}

    class UserAccessDeniedException(message: String) : Exception(message)
class NonceExpiredException(
    message: String = "Nonce expired or invalid",
    val code: String = "NONCE_EXPIRED"
) : RuntimeException(message)

    private fun HttpServletResponse.setFailureResponse(
        statusCode: Int,
        localResponse: LocalResponse
    ) {
        this.apply {
            contentType = ContentType.APPLICATION_JSON.toString()
            status = statusCode
            outputStream.println(
                localResponse
                    .toJson()
                    .toString()
            )
        }
    }


    @Component("myAuthenticationEntryPoint")
    class MyAuthenticationEntryPoint : AuthenticationEntryPoint {

        override fun commence(
            request: HttpServletRequest?,
            response: HttpServletResponse?,
            authException: AuthenticationException?
        ) {
            response?.setFailureResponse(
                HttpServletResponse.SC_UNAUTHORIZED,
                LocalResponse()
                    .setMessage(authException?.message!!)
                    .setError(Errors.ACCESS_DENIED.value)
                    .setAction(Actions.CANCEL.value)
            )
        }
        @ExceptionHandler(value = [NonceExpiredException::class])
        fun commence(
            request: HttpServletRequest?,
            response: HttpServletResponse?,
            e: NonceExpiredException?
        ) {
            response?.setFailureResponse(
                HttpServletResponse.SC_UNAUTHORIZED,
                LocalResponse()
                    .setMessage(e?.message ?: "Nonce expired")
                    .setError(e?.code ?: "NONCE_EXPIRED")
                    .setAction(Actions.RETRY.value)
            )
        }


        @ExceptionHandler(value = [UserAccessDeniedException::class])
        fun commence(
            request: HttpServletRequest?,
            response: HttpServletResponse?,
            e: UserAccessDeniedException?
        ) {
            response?.setFailureResponse(
                HttpServletResponse.SC_UNAUTHORIZED,
                LocalResponse()
                    .setMessage(e?.message!!)
                    .setError(Errors.ACCESS_DENIED.value)
                    .setAction(Actions.CANCEL.value)
            )
        }

        @ExceptionHandler(value = [Exception::class])
        fun commence(
            response: HttpServletResponse?,
            e: Exception?
        ) {
            response?.setFailureResponse(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                LocalResponse()
                    .setMessage(e?.message!!)
                    .setError(Errors.RESOURCE_NOT_FOUND.value)
                    .setAction(Actions.CANCEL.value)
            )
        }

    }
