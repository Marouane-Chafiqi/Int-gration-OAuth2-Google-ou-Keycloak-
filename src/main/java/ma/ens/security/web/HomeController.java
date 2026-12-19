package ma.ens.security.web;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayList;
import java.util.List;

@Controller
public class HomeController {

    private final ClientRegistrationRepository clientRegistrationRepository;

    public HomeController(ClientRegistrationRepository clientRegistrationRepository) {
        this.clientRegistrationRepository = clientRegistrationRepository;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    /** Page de connexion : un bouton par fournisseur configure (Google, Keycloak...). */
    @GetMapping("/login")
    public String login(Model model) {
        List<ClientRegistration> registrations = new ArrayList<>();
        if (clientRegistrationRepository instanceof Iterable<?> it) {
            for (Object o : it) {
                registrations.add((ClientRegistration) o);
            }
        }
        model.addAttribute("registrations", registrations);
        return "login";
    }

    @GetMapping("/profile")
    public String profile(Model model, @AuthenticationPrincipal OidcUser user) {
        String name = user.getFullName();
        if (name == null || name.isBlank()) {
            name = user.getPreferredUsername();
        }
        model.addAttribute("name", name);
        model.addAttribute("email", user.getEmail());
        model.addAttribute("picture", user.getPicture());          // null avec Keycloak par defaut
        model.addAttribute("issuer", user.getIssuer());
        model.addAttribute("claims", user.getClaims());            // tous les claims de l'ID Token
        return "profile";
    }
}
