import com.google.firebase.auth.FirebaseAuth
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter


@Component
class FirebaseTokenFilter : OncePerRequestFilter() {
    override fun doFilterInternal(req: HttpServletRequest, res: HttpServletResponse, chain: FilterChain) {
        val header = req.getHeader("Authorization") ?: run { chain.doFilter(req, res); return }
        if (!header.startsWith("Bearer ")) { chain.doFilter(req, res); return }
        try {
            val token = header.substring(7)
            val decoded = FirebaseAuth.getInstance().verifyIdToken(token)
            val auth = UsernamePasswordAuthenticationToken(decoded.uid, null, listOf())
            SecurityContextHolder.getContext().authentication = auth
        } catch (e: Exception) {
            res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token inválido")
            return
        }
        chain.doFilter(req, res)
    }
}