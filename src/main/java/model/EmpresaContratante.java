package model;

import java.util.Objects;

public class EmpresaContratante {
    private String razaoSocial;
    private String cnpj;
    private String telefone;
    private String endereco;
    private boolean excluida;

    public EmpresaContratante() {
    }

    public EmpresaContratante(String razaoSocial, String cnpj, String telefone, String endereco) {
        setRazaoSocial(razaoSocial);
        setCnpj(cnpj);
        setTelefone(telefone);
        setEndereco(endereco);
        this.excluida = false;
    }

    public static String normalizarCnpj(String cnpj) {
        return (cnpj == null) ? "" : cnpj.replaceAll("\\D", "");
    }

    public static boolean isCnpjValido(String cnpj) {
        String nums = normalizarCnpj(cnpj);
        if (nums.length() != 14 || nums.chars().distinct().count() == 1) {
            return false;
        }
        int[] pesos1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
        int[] pesos2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

        int soma1 = 0;
        for (int i = 0; i < 12; i++) {
            soma1 += (nums.charAt(i) - '0') * pesos1[i];
        }
        int d1 = (soma1 % 11 < 2) ? 0 : 11 - (soma1 % 11);

        int soma2 = 0;
        for (int i = 0; i < 13; i++) {
            soma2 += (nums.charAt(i) - '0') * pesos2[i];
        }
        int d2 = (soma2 % 11 < 2) ? 0 : 11 - (soma2 % 11);

        return (nums.charAt(12) - '0') == d1 && (nums.charAt(13) - '0') == d2;
    }

    public static String formatarCnpj(String cnpj) {
        String d = normalizarCnpj(cnpj);
        if (d.length() != 14) {
            return cnpj;
        }
        return d.substring(0, 2) + "." + d.substring(2, 5) + "." + d.substring(5, 8)
                + "/" + d.substring(8, 12) + "-" + d.substring(12, 14);
    }

    public String getRazaoSocial() {
        return razaoSocial;
    }

    public void setRazaoSocial(String razaoSocial) {
        if (razaoSocial == null || razaoSocial.trim().isEmpty()) {
            throw new IllegalArgumentException("A Razão Social da empresa é obrigatória.");
        }
        this.razaoSocial = razaoSocial.trim();
    }

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String cnpj) {
        if (!isCnpjValido(cnpj)) {
            throw new IllegalArgumentException("CNPJ inválido.");
        }
        this.cnpj = formatarCnpj(cnpj);
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = (telefone != null) ? telefone.trim() : "";
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = (endereco != null) ? endereco.trim() : "";
    }

    public boolean isExcluida() {
        return excluida;
    }

    public void setExcluida(boolean excluida) {
        this.excluida = excluida;
    }

    @Override
    public String toString() {
        return razaoSocial + " (" + cnpj + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EmpresaContratante that)) return false;
        return normalizarCnpj(cnpj).equals(normalizarCnpj(that.cnpj));
    }

    @Override
    public int hashCode() {
        return Objects.hash(normalizarCnpj(cnpj));
    }
}