package com.spotfacisa.spotfacisa.moderation;

import com.spotfacisa.spotfacisa.auth.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/users")
public class BlockController {
    private final BlockedUserRepository blocks;
    private final UserRepository users;
    public BlockController(BlockedUserRepository blocks, UserRepository users) { this.blocks = blocks; this.users = users; }

    @PostMapping("/block")
    public BlockedUser block(@Valid @RequestBody BlockRequest request, Authentication authentication) {
        String blocker = authentication.getName();
        String blocked = request.email().trim().toLowerCase();
        if (blocker.equals(blocked)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nao e permitido bloquear a propria conta.");
        if (!users.existsByEmail(blocked)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Perfil nao encontrado.");
        if (blocks.existsByBlockerEmailAndBlockedEmail(blocker, blocked)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Este perfil ja esta bloqueado.");
        BlockedUser item = new BlockedUser(); item.setBlockerEmail(blocker); item.setBlockedEmail(blocked);
        return blocks.save(item);
    }

    @DeleteMapping("/{email}/block")
    public void unblock(@PathVariable String email, Authentication authentication) {
        blocks.findByBlockerEmailAndBlockedEmail(authentication.getName(), email.toLowerCase())
                .ifPresentOrElse(blocks::delete, () -> { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Bloqueio nao encontrado."); });
    }

    public record BlockRequest(@NotBlank @Email String email) {}
}
