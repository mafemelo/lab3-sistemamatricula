package br.pucminas.prisma.security;

import br.pucminas.prisma.model.Usuario;
import br.pucminas.prisma.model.enums.Perfil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

/**
 * Gera e valida os tokens de acesso (assinados com HMAC-SHA256).
 * Formato: base64url("idUsuario|PERFIL|expiracaoEpoch") + "." + base64url(assinatura).
 * Sem a chave secreta do servidor não é possível forjar um token válido.
 */
@Service
public class TokenService {

    private static final String ALGORITMO = "HmacSHA256";
    private final byte[] chave;
    private final long horasValidade;

    public TokenService(@Value("${app.token.secret}") String segredo,
                        @Value("${app.token.horas-validade:8}") long horasValidade) {
        this.chave = segredo.getBytes(StandardCharsets.UTF_8);
        this.horasValidade = horasValidade;
    }

    /** Gera um token para o usuário que acabou de fazer login. */
    public String gerarToken(Usuario usuario) {
        long expira = Instant.now().plusSeconds(horasValidade * 3600).getEpochSecond();
        String conteudo = usuario.getId() + "|" + usuario.getPerfil().name() + "|" + expira;
        String conteudoB64 = b64(conteudo.getBytes(StandardCharsets.UTF_8));
        return conteudoB64 + "." + b64(assinar(conteudoB64));
    }

    /** Valida assinatura e validade; devolve o usuário do token, ou vazio se for inválido. */
    public Optional<UsuarioAutenticado> validar(String token) {
        try {
            String[] partes = token.split("\\.");
            if (partes.length != 2) return Optional.empty();
            byte[] esperada = assinar(partes[0]);
            byte[] recebida = Base64.getUrlDecoder().decode(partes[1]);
            if (!MessageDigest.isEqual(esperada, recebida)) return Optional.empty();

            String[] dados = new String(Base64.getUrlDecoder().decode(partes[0]), StandardCharsets.UTF_8).split("\\|");
            if (dados.length != 3) return Optional.empty();
            if (Instant.now().getEpochSecond() > Long.parseLong(dados[2])) return Optional.empty();
            return Optional.of(new UsuarioAutenticado(dados[0], Perfil.valueOf(dados[1])));
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    private byte[] assinar(String conteudo) {
        try {
            Mac mac = Mac.getInstance(ALGORITMO);
            mac.init(new SecretKeySpec(chave, ALGORITMO));
            return mac.doFinal(conteudo.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new IllegalStateException("Falha ao assinar token", e);
        }
    }

    private static String b64(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
