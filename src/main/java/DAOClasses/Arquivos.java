package DAOClasses;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

// Parte "mecanica" dos DAOs: controle de ids e tratamento de textos para busca.
// Os DAOs (DAOFuncionario, DAOLocal...) usam esta classe para nao repetir codigo.
public class Arquivos {

    // ---------------------------------------------------------------- ids

    private static String arquivoId(String nome) {
        return CheckPath.rootIds + "id" + nome + ".txt";
    }

    // so cria o arquivo de id (com 0) se ele ainda nao existir
    static void criaIdSeNecessario(String nome) {
        if (!new File(arquivoId(nome)).exists()) {
            gravarId(nome, 0);
        }
    }

    public static void incrementaId(String nome) {
        int id = lerId(nome);
        id++;
        gravarId(nome, id);
    }

    public static void gravarId(String nome, int i) {
        try (PrintWriter print = new PrintWriter(new FileWriter(arquivoId(nome)))) {
            print.print(i);
        } catch (IOException e) {
            System.out.println("Falha ao gravar o id de " + nome);
            e.printStackTrace();
        }
    }

    // retorna o ultimo id usado (0 se ainda nao tem registros) ou -1 em caso de falha
    public static int lerId(String nome) {
        try (Scanner sc = new Scanner(new File(arquivoId(nome)))) {
            if (sc.hasNextInt()) {
                return sc.nextInt();
            }
            System.out.println("Arquivo de id invalido: " + arquivoId(nome));
        } catch (FileNotFoundException e) {
            System.out.println("Arquivo de id nao encontrado: " + arquivoId(nome));
            e.printStackTrace();
        }
        return -1;
    }

    // Recupera contadores ausentes ou desatualizados a partir dos registros persistidos.
    static void sincronizaId(String nome, String arquivoDados) {
        int maiorId = 0;
        try (BufferedReader leitor = new BufferedReader(new FileReader(arquivoDados))) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                String[] campos = linha.split(";", 2);
                if (campos.length > 0) {
                    try {
                        maiorId = Math.max(maiorId, Integer.parseInt(campos[0].trim()));
                    } catch (NumberFormatException ignored) {
                        // Linhas malformadas sao ignoradas pelos DAOs.
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Erro ao recuperar o id de " + nome + " do arquivo: " + arquivoDados);
            e.printStackTrace();
            return;
        }

        if (lerId(nome) < maiorId) {
            gravarId(nome, maiorId);
        }
    }

    // ---------------------------------------------------- textos / buscas

    // tira o que quebraria o formato do TXT (o separador ; e quebras de linha)
    public static String limpa(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace(";", ",").replace("\r", " ").replace("\n", " ").trim();
    }

    // minusculo e sem acento, para a busca por nome ignorar "José" x "jose"
    public static String normaliza(String texto) {
        if (texto == null) {
            return "";
        }
        String comAcento = "áàâãäéèêëíìîïóòôõöúùûüç";
        String semAcento = "aaaaaeeeeiiiiooooouuuuc";
        StringBuilder resultado = new StringBuilder();
        for (char c : texto.toLowerCase().toCharArray()) {
            int posicao = comAcento.indexOf(c);
            if (posicao >= 0) {
                resultado.append(semAcento.charAt(posicao));
            } else {
                resultado.append(c);
            }
        }
        return resultado.toString().trim();
    }

    // deixa so os numeros, para a busca por CPF aceitar com ou sem pontos e traco
    public static String somenteDigitos(String texto) {
        if (texto == null) {
            return "";
        }
        StringBuilder digitos = new StringBuilder();
        for (char c : texto.toCharArray()) {
            if (Character.isDigit(c)) {
                digitos.append(c);
            }
        }
        return digitos.toString();
    }
}
