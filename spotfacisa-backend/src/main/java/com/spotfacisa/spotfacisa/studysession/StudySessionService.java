package com.spotfacisa.spotfacisa.studysession;

import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.spotfacisa.spotfacisa.moderation.BlockedUserRepository;

import java.time.Instant;
import java.util.List;

@Service
public class StudySessionService {
    private final StudySessionRepository sessions;
    private final MongoTemplate mongo;
    private final BlockedUserRepository blocks;

    public StudySessionService(StudySessionRepository sessions, MongoTemplate mongo, BlockedUserRepository blocks) {
        this.sessions = sessions;
        this.mongo = mongo;
        this.blocks = blocks;
    }

    public StudySession create(StudySession session, String email) {
        session.setCreatorEmail(email);
        session.getParticipantEmails().add(email);
        session.setParticipantCount(1);
        return sessions.save(session);
    }

    public List<StudySession> list() {
        return sessions.findByStatusAndStartsAtAfterOrderByStartsAtAsc("OPEN", Instant.now());
    }

    public List<StudySession> listCreatedBy(String email) {
        return sessions.findByCreatorEmailOrderByStartsAtAsc(email);
    }

    public StudySession get(String id) {
        return sessions.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Study Session nao encontrada."));
    }

    public StudySession join(String id, String email) {
        StudySession snapshot = get(id);
        if (blocks.existsByBlockerEmailAndBlockedEmail(email, snapshot.getCreatorEmail()) ||
                blocks.existsByBlockerEmailAndBlockedEmail(snapshot.getCreatorEmail(), email)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Esta participacao nao esta disponivel.");
        }
        Query query = Query.query(Criteria.where("_id").is(id)
                .and("status").is("OPEN")
                .and("participantEmails").ne(email)
                .and("participantCount").lt(snapshot.getCapacity()));
        StudySession updated = mongo.findAndModify(query,
                new Update().addToSet("participantEmails", email).inc("participantCount", 1),
                FindAndModifyOptions.options().returnNew(true), StudySession.class);
        if (updated != null) return updated;

        StudySession current = get(id);
        if (current.getParticipantEmails().contains(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Voce ja participa desta sessao.");
        }
        if (!"OPEN".equals(current.getStatus()) || current.getParticipantCount() >= current.getCapacity()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta sessao nao possui vagas disponiveis.");
        }
        throw new ResponseStatusException(HttpStatus.CONFLICT, "Nao foi possivel concluir a inscricao.");
    }

    public StudySession leave(String id, String email) {
        Query query = Query.query(Criteria.where("_id").is(id)
                .and("status").is("OPEN")
                .and("creatorEmail").ne(email)
                .and("participantEmails").is(email));
        StudySession updated = mongo.findAndModify(query,
                new Update().pull("participantEmails", email).inc("participantCount", -1),
                FindAndModifyOptions.options().returnNew(true), StudySession.class);
        if (updated != null) return updated;

        StudySession current = get(id);
        if (current.getCreatorEmail().equals(email)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O criador nao pode cancelar a propria participacao.");
        }
        throw new ResponseStatusException(HttpStatus.CONFLICT, "Voce nao participa desta sessao ou ela nao esta aberta.");
    }

    public StudySession cancel(String id, String email) {
        StudySession session = get(id);
        if (!session.getCreatorEmail().equals(email)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Somente o criador pode cancelar a sessao.");
        }
        session.setStatus("CANCELLED");
        return sessions.save(session);
    }
}
