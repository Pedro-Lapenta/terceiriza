package model;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class Operador {
    private String nomeCompleto;
    private String login;
    private String senhaHash;
    private PerfilOperador perfil;
    private boolean ativo;

    public Operador() {
        this.ativo = true;
    }

    public Operador(String nomeCompleto, String login, String senhaPura, PerfilOperador perfil) {
        setNomeCompleto(nomeCompleto);
        setLogin(login);
        setPerfil(perfil);
        definirNovaSenha(senhaPura);
        this.ativo = true;
    }

    public static String gerarSaltEHash(String senha) {
        validarFormatoSenha(senha);
        try {
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);
            byte[] hash = calcularPBKDF2(senha.toCharArray(), salt);
            return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Erro interno ao gerar hash criptográfico da senha.", e);
        }
    }

    public boolean validarSenha(String senhaInformada) {
        if (!ativo || senhaInformada == null || senhaHash == null || !senhaHash.contains(":")) {
            return false;
        }
        try {
            String[] partes = senhaHash.split(":", 2);
            byte[] salt = Base64.getDecoder().decode(partes[0]);
            byte[] hashEsperado = Base64.getDecoder().decode(partes[1]);
            byte[] hashCalculado = calcularPBKDF2(senhaInformada.toCharArray(), salt);
            return MessageDigest.isEqual(hashEsperado, hashCalculado);
        } catch (Exception e) {
            return false;
        }
    }

    private static byte[] calcularPBKDF2(char[] senha, byte[] salt)
            throws NoSuchAlgorithmException, InvalidKeySpecException {
        PBEKeySpec spec = new PBEKeySpec(senha, salt, 65536, 256);
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        return factory.generateSecret(spec).getEncoded();
    }

    public static void validarFormatoSenha(String senha) {
        if (senha == null || senha.length() < 6) {
            throw new IllegalArgumentException("A senha deve conter no mínimo 6 caracteres.");
        }
    }

    public void definirNovaSenha(String novaSenha) {
        this.senhaHash = gerarSaltEHash(novaSenha);
    }

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public void setNomeCompleto(String nomeCompleto) {
        if (nomeCompleto == null || nomeCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome completo do operador é obrigatório.");
        }
        this.nomeCompleto = nomeCompleto.trim();
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        if (login == null || login.trim().isEmpty()) {
            throw new IllegalArgumentException("O login do operador é obrigatório.");
        }
        this.login = login.trim();
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public PerfilOperador getPerfil() {
        return perfil;
    }

    public void setPerfil(PerfilOperador perfil) {
        if (perfil == null) {
            throw new IllegalArgumentException("O perfil do operador é obrigatório.");
        }
        this.perfil = perfil;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }
}