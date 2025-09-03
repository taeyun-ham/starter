package andalos.starter;

import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import andalos.starter.adapter.security.filter.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
// @EnableWebSecurity(debug = false)
@EnableWebSecurity
public class SecurityConfig {

	@Bean
	@Order(1)
	SecurityFilterChain apiSecurityFilterChain(HttpSecurity http,
		JwtAuthenticationFilter jwtAuthenticationFilter) throws Exception {
		/*
		 * security 에서의 authority 는 유저별 권한에 의한 resource 사용권한을 판별할 때 사용하는 것이 아니라
		 * 조금 더 넓은 범위의 권한을 체크할 때 사용하는것이 유용하다.
		 * 예)
		 *  /api/service url 은 회원
		 *  /api/admin   url 은 어드민
		 *  와 같은 url 을 서비스별로 분리하여 사용할 때
		 */
		return http
			.securityMatcher("/api/service/**")                 // 이 체인은 /api/** 에만 적용
			.httpBasic(AbstractHttpConfigurer::disable)
			.csrf(AbstractHttpConfigurer::disable)      // REST: CSRF 비활성화
			.sessionManagement(sm ->
				sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // 세션 미사용
			.addFilterBefore(
				jwtAuthenticationFilter,
				UsernamePasswordAuthenticationFilter.class
			)
			.authorizeHttpRequests(auth -> auth
				// .requestMatchers("/api/**").hasAuthority("ROLE_MEMBER")
				.requestMatchers("/api/service/login").permitAll()   // 로그인 URL은 인증 제외
				.requestMatchers("/api/service/**").authenticated()
			)
			.build();
	}

	@Bean
	@Order(2)
	SecurityFilterChain adminSecurityFilterChain(HttpSecurity http,
		JwtAuthenticationFilter jwtAuthenticationFilter) throws Exception {
		/*
		 * security 에서의 authority 는 유저별 권한에 의한 resource 사용권한을 판별할 때 사용하는 것이 아니라
		 * 조금 더 넓은 범위의 권한을 체크할 때 사용하는것이 유용하다.
		 * 예)
		 *  /api/service url 은 회원
		 *  /api/admin   url 은 어드민
		 *  와 같은 url 을 서비스별로 분리하여 사용할 때
		 */
		return http
			.securityMatcher("/api/admin/**")                 // 이 체인은 /api/** 에만 적용
			.httpBasic(AbstractHttpConfigurer::disable)
			.csrf(AbstractHttpConfigurer::disable)      // REST: CSRF 비활성화
			.sessionManagement(sm ->
				sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // 세션 미사용
			.addFilterBefore(
				jwtAuthenticationFilter,
				UsernamePasswordAuthenticationFilter.class
			)
			.authorizeHttpRequests(auth -> auth
				// .requestMatchers("/api/admin/**").hasAuthority("ROLE_ADMIN")
				.requestMatchers("/api/admin/login").permitAll()   // 로그인 URL은 인증 제외
				.requestMatchers("/api/admin/**").authenticated()
			)
			.build();
	}

	// 나머지 모든 경로 기본 체인 (permitAll)
	@Bean
	@Order(3)
	// api 체인보다 뒤에서 평가되어도 OK
	SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
		return http
			.httpBasic(AbstractHttpConfigurer::disable)
			.csrf(AbstractHttpConfigurer::disable)
			.authorizeHttpRequests(auth -> auth
				// 정적 리소스 허용 (부트가 인식하는 common locations: /css/**, /js/**, /images/** 등)
				.requestMatchers(PathRequest.toStaticResources().atCommonLocations()).permitAll()
				// 파비콘 등 개별 추가 허용이 필요하면:
				.requestMatchers("/favicon.ico", "/webjars/**").permitAll()
				// 공개 엔드포인트
				.requestMatchers("/oauth/token", "/health").permitAll()
				// 나머지 전부 허용(앱 정책에 맞게 조정)
				.anyRequest().permitAll()
			)
			.build();
	}
}
