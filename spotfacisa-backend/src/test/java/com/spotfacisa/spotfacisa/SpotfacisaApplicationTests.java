package com.spotfacisa.spotfacisa;

import com.jayway.jsonpath.JsonPath;
import com.spotfacisa.spotfacisa.auth.UserRepository;
import com.spotfacisa.spotfacisa.event.CampusEventRepository;
import com.spotfacisa.spotfacisa.moderation.BlockedUserRepository;
import com.spotfacisa.spotfacisa.moderation.ReportRepository;
import com.spotfacisa.spotfacisa.playlist.PlaylistRepository;
import com.spotfacisa.spotfacisa.studysession.StudySessionRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.mongodb.uri=mongodb://localhost:27017/spotfacisa-test")
@AutoConfigureMockMvc
class SpotfacisaApplicationTests {
	private static final String PASSWORD = "Senha-de-teste-26";
	@Autowired private MockMvc mvc;
	@Autowired private UserRepository users;
	@Autowired private StudySessionRepository sessions;
	@Autowired private PlaylistRepository playlists;
	@Autowired private CampusEventRepository events;
	@Autowired private ReportRepository reports;
	@Autowired private BlockedUserRepository blocks;
	private final List<String> testEmails = new ArrayList<>();
	private final List<String> sessionIds = new ArrayList<>();
	private final List<String> playlistIds = new ArrayList<>();
	private final List<String> eventIds = new ArrayList<>();
	private final List<String> reportIds = new ArrayList<>();
	private final List<String> blockIds = new ArrayList<>();

	@Test
	void contextLoadsAndProtectsStudySessions() throws Exception {
		mvc.perform(get("/api/v1/study-sessions")).andExpect(status().isUnauthorized());
	}

	@Test
	void corsAllowsProfilePatchPreflightFromLocalFrontend() throws Exception {
		mvc.perform(options("/api/v1/profiles/me")
				.header("Origin", "http://localhost:4200")
				.header("Access-Control-Request-Method", "PATCH")
				.header("Access-Control-Request-Headers", "authorization,content-type"))
				.andExpect(status().isOk())
				.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header()
					.string("Access-Control-Allow-Origin", "http://localhost:4200"))
				.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header()
					.string("Access-Control-Allow-Methods", org.hamcrest.Matchers.containsString("PATCH")));
	}

	@Test
	void registersAndAuthenticatesWithoutReturningPasswordHash() throws Exception {
		String email = newEmail();
		mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"" + email + "\",\"password\":\"" + PASSWORD + "\",\"displayName\":\"Teste Spotfacisa\"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.email").value(email))
				.andExpect(jsonPath("$.passwordHash").doesNotExist());

		mvc.perform(post("/api/v1/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"" + email + "\",\"password\":\"" + PASSWORD + "\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.role").value("STUDENT"));
		org.junit.jupiter.api.Assertions.assertTrue(users.findByEmail(email).orElseThrow().getPasswordHash().startsWith("$2"));
		mvc.perform(post("/api/v1/auth/login")
				.contentType(MediaType.APPLICATION_JSON).content("{\"email\":\"" + email + "\",\"password\":\"senha-errada\"}"))
				.andExpect(status().isUnauthorized());
		String unknown = "inexistente-" + UUID.randomUUID() + "@example.org";
		mvc.perform(post("/api/v1/auth/login")
				.contentType(MediaType.APPLICATION_JSON).content("{\"email\":\"" + unknown + "\",\"password\":\"" + PASSWORD + "\"}"))
				.andExpect(status().isNotFound());
		mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"" + email + "\",\"password\":\"" + PASSWORD + "\",\"displayName\":\"Teste Spotfacisa\"}"))
				.andExpect(status().isConflict());
	}

	@Test
	void profileFieldsStayPrivateByDefault() throws Exception {
		String owner = register("Ana Perfil");
		String viewer = register("Outro Estudante");
		String ownerId = users.findByEmail(owner).orElseThrow().getId();
		mvc.perform(patch("/api/v1/profiles/me").header("Authorization", basic(owner))
				.contentType(MediaType.APPLICATION_JSON).content("{\"course\":\"Computacao\"}"))
				.andExpect(status().isOk());

		mvc.perform(get("/api/v1/profiles/" + ownerId).header("Authorization", basic(viewer)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.course").value(nullValue()));
	}

	@Test
	void studySessionPreventsDuplicateAndOverCapacityJoins() throws Exception {
		String creator = register("Criador da Sessao");
		String second = register("Segundo participante");
		String third = register("Terceiro participante");
		String body = "{\"title\":\"Revisao de algoritmos\",\"description\":\"Exemplo de teste\",\"startsAt\":\"" +
				Instant.now().plusSeconds(86400) + "\",\"durationMinutes\":60,\"modality\":\"ONLINE\",\"locationOrLink\":\"https://example.org/sala\",\"capacity\":2}";
		mvc.perform(post("/api/v1/study-sessions").header("Authorization", basic(creator))
				.contentType(MediaType.APPLICATION_JSON).content(body.replace("ONLINE", "null")))
				.andExpect(status().isBadRequest());
		MvcResult created = mvc.perform(post("/api/v1/study-sessions").header("Authorization", basic(creator))
				.contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.participantCount").value(1))
				.andExpect(jsonPath("$.creatorEmail").doesNotExist())
				.andReturn();
		String id = JsonPath.read(created.getResponse().getContentAsString(), "$.id");
		sessionIds.add(id);

		mvc.perform(post("/api/v1/study-sessions/" + id + "/participants/me").header("Authorization", basic(second)))
				.andExpect(status().isOk()).andExpect(jsonPath("$.participantCount").value(2));
		mvc.perform(post("/api/v1/study-sessions/" + id + "/participants/me").header("Authorization", basic(second)))
				.andExpect(status().isConflict());
		mvc.perform(post("/api/v1/study-sessions/" + id + "/participants/me").header("Authorization", basic(third)))
				.andExpect(status().isConflict());
		mvc.perform(delete("/api/v1/study-sessions/" + id + "/participants/me").header("Authorization", basic(second)))
				.andExpect(status().isOk()).andExpect(jsonPath("$.participantCount").value(1));
	}

	@Test
	void rejectsInvalidRegistration() throws Exception {
		mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"not-an-email\",\"password\":\"short\",\"displayName\":\"x\"}"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void playlistUsesExternalHttpsLinksAndKeepsPrivateListsHidden() throws Exception {
		String owner = register("Playlist owner");
		String privateTitle = "Privada " + UUID.randomUUID();
		String body = "{\"title\":\"" + privateTitle + "\",\"context\":\"FOCUS\",\"description\":\"Faixas para estudar\",\"visibility\":\"PRIVATE\"}";
		MvcResult created = mvc.perform(post("/api/v1/playlists").header("Authorization", basic(owner))
				.contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isCreated()).andExpect(jsonPath("$.ownerEmail").doesNotExist()).andReturn();
		String id = JsonPath.read(created.getResponse().getContentAsString(), "$.id");
		playlistIds.add(id);

		mvc.perform(get("/api/v1/playlists")).andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@.id == '" + id + "')]").isEmpty());
		mvc.perform(get("/api/v1/playlists/" + id)).andExpect(status().isNotFound());
		mvc.perform(post("/api/v1/playlists/" + id + "/tracks").header("Authorization", basic(owner))
				.contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"Track\",\"externalUrl\":\"javascript:alert(1)\"}"))
				.andExpect(status().isBadRequest());
		mvc.perform(post("/api/v1/playlists/" + id + "/tracks").header("Authorization", basic(owner))
				.contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"Track\",\"provider\":\"Example\",\"externalUrl\":\"https://example.org/track\"}"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.tracks.length()").value(1));
	}

	@Test
	void profileContentEndpointsReturnOnlyTheAuthenticatedUsersCreations() throws Exception {
		String owner = register("Criador do perfil");
		String other = register("Outro criador");

		String ownerPlaylistBody = "{\"title\":\"Playlist do perfil\",\"context\":\"FOCUS\",\"visibility\":\"PRIVATE\"}";
		MvcResult ownerPlaylist = mvc.perform(post("/api/v1/playlists").header("Authorization", basic(owner))
				.contentType(MediaType.APPLICATION_JSON).content(ownerPlaylistBody)).andExpect(status().isCreated()).andReturn();
		playlistIds.add(JsonPath.read(ownerPlaylist.getResponse().getContentAsString(), "$.id"));
		String otherPlaylistBody = "{\"title\":\"Playlist alheia\",\"context\":\"READING\",\"visibility\":\"PUBLIC\"}";
		MvcResult otherPlaylist = mvc.perform(post("/api/v1/playlists").header("Authorization", basic(other))
				.contentType(MediaType.APPLICATION_JSON).content(otherPlaylistBody)).andExpect(status().isCreated()).andReturn();
		playlistIds.add(JsonPath.read(otherPlaylist.getResponse().getContentAsString(), "$.id"));
		mvc.perform(get("/api/v1/playlists/mine").header("Authorization", basic(owner)))
				.andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].title").value("Playlist do perfil"));
		mvc.perform(get("/api/v1/playlists/mine")).andExpect(status().isUnauthorized());

		String ownerSessionBody = "{\"title\":\"Sessao do perfil\",\"startsAt\":\"" + Instant.now().plusSeconds(86400) +
				"\",\"durationMinutes\":60,\"modality\":\"ONLINE\",\"locationOrLink\":\"https://example.org/owner\",\"capacity\":5}";
		MvcResult ownerSession = mvc.perform(post("/api/v1/study-sessions").header("Authorization", basic(owner))
				.contentType(MediaType.APPLICATION_JSON).content(ownerSessionBody)).andExpect(status().isCreated()).andReturn();
		sessionIds.add(JsonPath.read(ownerSession.getResponse().getContentAsString(), "$.id"));
		String otherSessionBody = ownerSessionBody.replace("Sessao do perfil", "Sessao alheia");
		MvcResult otherSession = mvc.perform(post("/api/v1/study-sessions").header("Authorization", basic(other))
				.contentType(MediaType.APPLICATION_JSON).content(otherSessionBody)).andExpect(status().isCreated()).andReturn();
		sessionIds.add(JsonPath.read(otherSession.getResponse().getContentAsString(), "$.id"));
		mvc.perform(get("/api/v1/study-sessions/mine").header("Authorization", basic(owner)))
				.andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].title").value("Sessao do perfil"));
		mvc.perform(get("/api/v1/study-sessions/mine")).andExpect(status().isUnauthorized());

		String ownerEventBody = "{\"title\":\"Evento do perfil\",\"startsAt\":\"" + Instant.now().plusSeconds(172800) + "\",\"location\":\"Bloco A\"}";
		MvcResult ownerEvent = mvc.perform(post("/api/v1/events").header("Authorization", basic(owner))
				.contentType(MediaType.APPLICATION_JSON).content(ownerEventBody)).andExpect(status().isCreated()).andReturn();
		eventIds.add(JsonPath.read(ownerEvent.getResponse().getContentAsString(), "$.id"));
		String otherEventBody = ownerEventBody.replace("Evento do perfil", "Evento alheio");
		MvcResult otherEvent = mvc.perform(post("/api/v1/events").header("Authorization", basic(other))
				.contentType(MediaType.APPLICATION_JSON).content(otherEventBody)).andExpect(status().isCreated()).andReturn();
		eventIds.add(JsonPath.read(otherEvent.getResponse().getContentAsString(), "$.id"));
		mvc.perform(get("/api/v1/events/mine").header("Authorization", basic(owner)))
				.andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].title").value("Evento do perfil"));
		mvc.perform(get("/api/v1/events/mine")).andExpect(status().isUnauthorized());
	}

	@Test
	void campusEventIsOnlyVisibleToAuthenticatedCommunityMembersByDefault() throws Exception {
		String organizer = register("Organizador");
		String body = "{\"title\":\"Roda de conversa\",\"description\":\"Encontro no campus\",\"startsAt\":\"" +
				Instant.now().plusSeconds(172800) + "\",\"location\":\"Bloco A\"}";
		mvc.perform(post("/api/v1/events").contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isUnauthorized());
		MvcResult created = mvc.perform(post("/api/v1/events").header("Authorization", basic(organizer))
				.contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.organizerEmail").doesNotExist())
				.andExpect(jsonPath("$.organizerDisplayName").value("Organizador"))
				.andReturn();
		String id = JsonPath.read(created.getResponse().getContentAsString(), "$.id");
		eventIds.add(id);
		mvc.perform(get("/api/v1/events")).andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
		mvc.perform(get("/api/v1/events/" + id).header("Authorization", basic(organizer)))
				.andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Roda de conversa"));

		String publicBody = "{\"title\":\"Evento aberto\",\"startsAt\":\"" + Instant.now().plusSeconds(259200) +
				"\",\"location\":\"Auditorio\",\"visibility\":\"PUBLIC\"}";
		MvcResult publicEvent = mvc.perform(post("/api/v1/events").header("Authorization", basic(organizer))
				.contentType(MediaType.APPLICATION_JSON).content(publicBody)).andExpect(status().isCreated())
				.andExpect(jsonPath("$.visibility").value("PUBLIC")).andReturn();
		String publicId = JsonPath.read(publicEvent.getResponse().getContentAsString(), "$.id"); eventIds.add(publicId);
		mvc.perform(get("/api/v1/events/" + publicId)).andExpect(status().isOk())
				.andExpect(jsonPath("$.title").value("Evento aberto"));
		mvc.perform(post("/api/v1/events").header("Authorization", basic(organizer))
				.contentType(MediaType.APPLICATION_JSON).content(publicBody.replace("PUBLIC", "PRIVATE")))
				.andExpect(status().isBadRequest());
	}

	@Test
	void reportsNeedReviewAndOnlyModeratorsCanAccessQueue() throws Exception {
		String student = register("Reportante");
		String eventBody = "{\"title\":\"Evento para denuncia\",\"startsAt\":\"" + Instant.now().plusSeconds(172800) + "\",\"location\":\"Bloco B\"}";
		MvcResult eventResult = mvc.perform(post("/api/v1/events").header("Authorization", basic(student))
				.contentType(MediaType.APPLICATION_JSON).content(eventBody)).andExpect(status().isCreated()).andReturn();
		String eventId = JsonPath.read(eventResult.getResponse().getContentAsString(), "$.id"); eventIds.add(eventId);
		String body = "{\"targetType\":\"EVENT\",\"targetId\":\"" + eventId + "\",\"reason\":\"PRIVACY\",\"details\":\"Conteudo de teste\"}";
		mvc.perform(post("/api/v1/reports").header("Authorization", basic(student)).contentType(MediaType.APPLICATION_JSON)
				.content(body.replace(eventId, "fake-event-id"))).andExpect(status().isNotFound());
		MvcResult created = mvc.perform(post("/api/v1/reports").header("Authorization", basic(student))
				.contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isCreated()).andReturn();
		String reportId = JsonPath.read(created.getResponse().getContentAsString(), "$.id"); reportIds.add(reportId);
		mvc.perform(post("/api/v1/reports").header("Authorization", basic(student))
				.contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isConflict());
		mvc.perform(get("/api/v1/moderation/reports").header("Authorization", basic(student)))
				.andExpect(status().isForbidden());

		String moderator = register("Moderador");
		var moderatorUser = users.findByEmail(moderator).orElseThrow(); moderatorUser.setRole("MODERATOR"); users.save(moderatorUser);
		mvc.perform(patch("/api/v1/moderation/reports/" + reportId).header("Authorization", basic(moderator))
				.contentType(MediaType.APPLICATION_JSON).content("{\"decision\":\"NO_ACTION\",\"justification\":\"Revisado em teste\"}"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.status").value("RESOLVED"));
	}

	@Test
	void blockPreventsJoiningStudySession() throws Exception {
		String creator = register("Dono da sessao");
		String blocked = register("Participante bloqueado");
		mvc.perform(post("/api/v1/users/block").header("Authorization", basic(creator))
				.contentType(MediaType.APPLICATION_JSON).content("{\"email\":\"" + creator + "\"}"))
				.andExpect(status().isBadRequest());
		MvcResult block = mvc.perform(post("/api/v1/users/block").header("Authorization", basic(creator))
				.contentType(MediaType.APPLICATION_JSON).content("{\"email\":\"" + blocked + "\"}"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.blockerEmail").doesNotExist()).andReturn();
		blockIds.add(JsonPath.read(block.getResponse().getContentAsString(), "$.id"));
		mvc.perform(post("/api/v1/users/block").header("Authorization", basic(creator))
				.contentType(MediaType.APPLICATION_JSON).content("{\"email\":\"" + blocked + "\"}"))
				.andExpect(status().isConflict());
		String body = "{\"title\":\"Sessao restrita\",\"startsAt\":\"" + Instant.now().plusSeconds(86400) +
				"\",\"durationMinutes\":45,\"modality\":\"ONLINE\",\"locationOrLink\":\"https://example.org/sala\",\"capacity\":4}";
		MvcResult created = mvc.perform(post("/api/v1/study-sessions").header("Authorization", basic(creator))
				.contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isCreated()).andReturn();
		String id = JsonPath.read(created.getResponse().getContentAsString(), "$.id"); sessionIds.add(id);
		mvc.perform(post("/api/v1/study-sessions/" + id + "/participants/me").header("Authorization", basic(blocked)))
				.andExpect(status().isForbidden());
	}

	@AfterEach
	void cleanTestData() {
		blocks.deleteAllById(blockIds);
		reports.deleteAllById(reportIds);
		events.deleteAllById(eventIds);
		playlists.deleteAllById(playlistIds);
		sessions.deleteAllById(sessionIds);
		testEmails.forEach(email -> users.findByEmail(email).ifPresent(users::delete));
		sessionIds.clear();
		playlistIds.clear(); eventIds.clear(); reportIds.clear(); blockIds.clear();
		testEmails.clear();
	}

	private String register(String displayName) throws Exception {
		String email = newEmail();
		mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"" + email + "\",\"password\":\"" + PASSWORD + "\",\"displayName\":\"" + displayName + "\"}"))
				.andExpect(status().isCreated());
		return email;
	}

	private String newEmail() {
		String email = "teste-" + UUID.randomUUID() + "@example.org";
		testEmails.add(email);
		return email;
	}

	private String basic(String email) {
		return "Basic " + Base64.getEncoder().encodeToString((email + ":" + PASSWORD).getBytes(StandardCharsets.UTF_8));
	}

}
