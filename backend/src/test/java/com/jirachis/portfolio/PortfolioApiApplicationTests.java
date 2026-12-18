
package com.jirachis.portfolio;

import com.jayway.jsonpath.JsonPath;
import com.jirachis.portfolio.admin.Administrator;
import com.jirachis.portfolio.admin.AdministratorRepository;
import com.jirachis.portfolio.content.Skill;
import com.jirachis.portfolio.content.SkillRepository;
import com.jirachis.portfolio.media.ProjectImage;
import com.jirachis.portfolio.media.ProjectImageRepository;
import com.jirachis.portfolio.project.Project;
import com.jirachis.portfolio.project.ProjectRepository;
import com.jirachis.portfolio.project.ProjectRequest;
import com.jirachis.portfolio.project.ProjectService;
import com.jirachis.portfolio.project.ProjectStatus;

import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockCookie;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PortfolioApiApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AdministratorRepository administrators;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private ProjectRepository projects;

    @Autowired
    private ProjectImageRepository projectImages;

    @Autowired
    private SkillRepository skills;

    @Autowired
    private CsrfTokenRepository csrfTokenRepository;

    @Autowired
    private FilterChainProxy springSecurityFilterChain;

    @AfterEach
    void restoreConfiguredCsrfRepository() {
        ReflectionTestUtils.setField(
                findCsrfFilter(),
                "tokenRepository",
                csrfTokenRepository
        );
    }

    private CsrfFilter findCsrfFilter() {
        return springSecurityFilterChain
                .getFilterChains()
                .stream()
                .flatMap(chain -> chain.getFilters().stream())
                .filter(CsrfFilter.class::isInstance)
                .map(CsrfFilter.class::cast)
                .findFirst()
                .orElseThrow(() ->
                        new AssertionError(
                                "No CsrfFilter found in security chain"
                        )
                );
    }

    @Test
    void contextLoads() {
    }

    // --------------------------------------------------
    // CSRF SECURITY TESTS
    // --------------------------------------------------

    @Test
    void csrfRepositoryIsCookieBased() {
        assertInstanceOf(
                CookieCsrfTokenRepository.class,
                csrfTokenRepository
        );
    }

    @Test
    void activeCsrfFilterUsesConfiguredCookieRepository() {
        CsrfFilter csrfFilter = findCsrfFilter();

        Object actualRepository = ReflectionTestUtils.getField(
                csrfFilter,
                "tokenRepository"
        );

        assertNotNull(actualRepository);

        assertInstanceOf(
                CookieCsrfTokenRepository.class,
                actualRepository
        );

        assertSame(csrfTokenRepository, actualRepository);
    }

    @Test
    void activeCsrfFilterUsesSpaRequestHandler() {
        CsrfFilter csrfFilter = findCsrfFilter();

        Object actualHandler = ReflectionTestUtils.getField(
                csrfFilter,
                "requestHandler"
        );

        assertNotNull(actualHandler);
    }

    @Test
    void spaCsrfCookieAndHeaderAllowLoginRequestToReachAuthentication()
            throws Exception {

        MvcResult csrfResult = mockMvc.perform(
                        get("/api/v1/auth/csrf")
                )
                .andExpect(status().isOk())
                .andReturn();

        var csrfCookie = csrfResult.getResponse()
                .getCookie("XSRF-TOKEN");

        assertNotNull(csrfCookie);

        String csrfToken = JsonPath.read(
                csrfResult.getResponse().getContentAsString(),
                "$.token"
        );

        mockMvc.perform(
                        post("/api/v1/auth/login")
                                .cookie(new MockCookie(
                                        csrfCookie.getName(),
                                        csrfCookie.getValue()
                                ))
                                .header("X-XSRF-TOKEN", csrfToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "email": "unknown@example.com",
                                            "password": "not-a-password"
                                        }
                                        """)
                )
                .andExpect(status().isUnauthorized());
    }

    // --------------------------------------------------
    // CORS SECURITY TESTS
    // --------------------------------------------------

    @Test
    void corsAllowsConfiguredFrontendOriginWithCredentials()
            throws Exception {

        mockMvc.perform(
                        options("/api/v1/auth/login")
                                .header(
                                        "Origin",
                                        "http://localhost:3000"
                                )
                                .header(
                                        "Access-Control-Request-Method",
                                        "POST"
                                )
                                .header(
                                        "Access-Control-Request-Headers",
                                        "content-type,x-xsrf-token"
                                )
                )
                .andExpect(status().isOk())
                .andExpect(header().string(
                        "Access-Control-Allow-Origin",
                        "http://localhost:3000"
                ))
                .andExpect(header().string(
                        "Access-Control-Allow-Credentials",
                        "true"
                ));
    }

    @Test
    void corsRejectsUnconfiguredFrontendOrigin() throws Exception {

        mockMvc.perform(
                        options("/api/v1/auth/login")
                                .header(
                                        "Origin",
                                        "https://evil.example"
                                )
                                .header(
                                        "Access-Control-Request-Method",
                                        "POST"
                                )
                )
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist(
                        "Access-Control-Allow-Origin"
                ));
    }

    // --------------------------------------------------
    // AUTHENTICATION COOKIE SECURITY TESTS
    // --------------------------------------------------

    @Test
    void authenticationCookieContainsExpectedSecurityAttributes()
            throws Exception {

        String email = "cookie-test@example.com";

        administrators.findByEmailIgnoreCase(email)
                .orElseGet(() -> administrators.save(
                        new Administrator(
                                email,
                                passwordEncoder.encode(
                                        "test-password-123"
                                ),
                                "Cookie Test Admin"
                        )
                ));

        MvcResult result = mockMvc.perform(
                        post("/api/v1/auth/login")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "email": "cookie-test@example.com",
                                            "password": "test-password-123"
                                        }
                                        """)
                )
                .andExpect(status().isOk())
                .andReturn();

        String setCookie = result.getResponse()
                .getHeader("Set-Cookie");

        assertNotNull(setCookie);
        assertTrue(setCookie.startsWith("portfolio_auth="));
        assertTrue(setCookie.contains("HttpOnly"));
        assertTrue(setCookie.contains("Path=/"));
        assertTrue(setCookie.contains("SameSite=Lax"));
        assertFalse(setCookie.contains("Secure"));
    }

    @Test
    void logoutExpiresAuthenticationCookieWithMatchingSecurityAttributes()
            throws Exception {

        MvcResult result = mockMvc.perform(
                        post("/api/v1/auth/logout")
                                .with(csrf())
                )
                .andExpect(status().isOk())
                .andReturn();

        String setCookie = result.getResponse()
                .getHeader("Set-Cookie");

        assertNotNull(setCookie);
        assertTrue(setCookie.startsWith("portfolio_auth="));
        assertTrue(setCookie.contains("HttpOnly"));
        assertTrue(setCookie.contains("Path=/"));
        assertTrue(setCookie.contains("SameSite=Lax"));
        assertTrue(setCookie.contains("Max-Age=0"));
        assertFalse(setCookie.contains("Secure"));
    }


@Test
void csrfCookieContainsExpectedSecurityAttributes() throws Exception {
    MvcResult result = mockMvc.perform(get("/api/v1/auth/csrf"))
            .andExpect(status().isOk())
            .andReturn();

    var csrfCookie = result.getResponse().getCookie("XSRF-TOKEN");

    assertNotNull(csrfCookie);

    // Only one CSRF cookie should be generated.
    assertEquals(1, result.getResponse().getCookies().length);

    // Verify the actual cookie attributes.
    assertEquals("/", csrfCookie.getPath());
    assertEquals("Lax", csrfCookie.getAttribute("SameSite"));
    assertFalse(csrfCookie.getSecure());
    assertFalse(csrfCookie.isHttpOnly());

    // Verify that the endpoint returns a CSRF token.
    String responseBody = result.getResponse().getContentAsString();

    String csrfToken = JsonPath.read(responseBody, "$.token");

    assertNotNull(csrfToken);
    assertFalse(csrfToken.isBlank());

    // The response token must match the CSRF cookie.
    assertEquals(csrfCookie.getValue(), csrfToken);
}

    // --------------------------------------------------
    // AUTHENTICATION TESTS
    // --------------------------------------------------

    @Test
    void administratorCanLoginAndAccessProtectedEndpoint()
            throws Exception {

        String email = "admin@example.com";

        administrators.findByEmailIgnoreCase(email)
                .orElseGet(() -> administrators.save(
                        new Administrator(
                                email,
                                passwordEncoder.encode(
                                        "test-password-123"
                                ),
                                "Test Admin"
                        )
                ));

        MvcResult login = mockMvc.perform(
                        post("/api/v1/auth/login")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "email": "admin@example.com",
                                            "password": "test-password-123"
                                        }
                                        """)
                )
                .andExpect(status().isOk())
                .andExpect(cookie().httpOnly(
                        "portfolio_auth",
                        true
                ))
                .andReturn();

        var authCookie = login.getResponse()
                .getCookie("portfolio_auth");

        assertNotNull(authCookie);

        MockCookie authenticationCookie = new MockCookie(
                "portfolio_auth",
                authCookie.getValue()
        );

        mockMvc.perform(
                        get("/api/v1/admin/me")
                                .cookie(authenticationCookie)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void administratorEndpointsRejectUnauthenticatedRequests()
            throws Exception {

        mockMvc.perform(get("/api/v1/admin/me"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/admin/projects"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/admin/contact-messages"))
                .andExpect(status().isForbidden());
    }

    @Test
    void loginRejectsInvalidCredentials() throws Exception {

        mockMvc.perform(
                        post("/api/v1/auth/login")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "email": "unknown@example.com",
                                            "password": "not-a-password"
                                        }
                                        """)
                )
                .andExpect(status().isUnauthorized());
    }

    // --------------------------------------------------
    // PUBLIC CONTACT TESTS
    // --------------------------------------------------

    @Test
    void publicContactSubmissionAcceptsValidMessage()
            throws Exception {

        mockMvc.perform(
                        post("/api/v1/public/contact")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "senderName": "Ada Lovelace",
                                            "senderEmail": "ada@example.com",
                                            "subject": "Hello",
                                            "message": "I would like to discuss a project."
                                        }
                                        """)
                )
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.message").value(
                        "Your message has been received."
                ));
    }

    @Test
    void publicContactSubmissionRejectsInvalidMessage()
            throws Exception {

        mockMvc.perform(
                        post("/api/v1/public/contact")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "senderName": "",
                                            "senderEmail": "invalid",
                                            "message": "short"
                                        }
                                        """)
                )
                .andExpect(status().isBadRequest());
    }

    // --------------------------------------------------
    // PUBLIC PROJECT TESTS
    // --------------------------------------------------

    @Test
    void publicProjectSearchReturnsOnlyPublishedProjects() {

        projectService.create(new ProjectRequest(
                "Published Sample",
                null,
                "A searchable project",
                "Project description",
                null,
                null,
                null,
                Set.of(),
                ProjectStatus.PUBLISHED,
                false,
                0
        ));

        projectService.create(new ProjectRequest(
                "Draft Sample",
                null,
                "Not public",
                "Draft description",
                null,
                null,
                null,
                Set.of(),
                ProjectStatus.DRAFT,
                false,
                1
        ));

        var results = projectService.publicProjects(
                "searchable",
                null,
                null,
                0,
                10
        );

        assertEquals(1, results.getTotalElements());

        assertEquals(
                "published-sample",
                results.getContent().getFirst().slug()
        );
    }

    @Test
    void publicProjectSearchCanFilterByTechnology() {

        Skill java = skills.save(new Skill(
                "Java Search Filter",
                "java-search-filter",
                "Backend",
                null,
                0
        ));

        projectService.create(new ProjectRequest(
                "Technology Filter Sample",
                null,
                "Filterable",
                "Description",
                null,
                null,
                null,
                Set.of(java.getId()),
                ProjectStatus.PUBLISHED,
                false,
                0
        ));

        var results = projectService.publicProjects(
                null,
                null,
                "java search",
                0,
                10
        );

        assertEquals(1, results.getTotalElements());

        assertEquals(
                "technology-filter-sample",
                results.getContent().getFirst().slug()
        );
    }

    // --------------------------------------------------
    // PROJECT IMAGE SECURITY TESTS
    // --------------------------------------------------

    @Test
    void unpublishedProjectImagesAreNotPubliclyAccessible()
            throws Exception {

        Project draft = projects.save(new Project(
                "Private Image Project",
                "private-image-project",
                null,
                "Draft",
                null,
                null,
                null,
                Set.of()
        ));

        ProjectImage image = projectImages.save(new ProjectImage(
                draft,
                "not-read-for-draft.png",
                "private.png",
                "image/png",
                8,
                "Private image",
                0
        ));

        mockMvc.perform(
                        get(
                                "/api/v1/public/project-images/{imageId}",
                                image.getId()
                        )
                )
                .andExpect(status().isNotFound());
    }
}
