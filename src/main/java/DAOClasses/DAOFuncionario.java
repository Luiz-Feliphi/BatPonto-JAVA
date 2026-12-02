package DAOClasses;

import ModelClasses.criaRegistro.Funcionario;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class DAOFuncionario {
    /*
        Os funcionarios ficam no TXT (TxtDB/dblFuncionarios.txt), uma linha por funcionario:
        id_unico;CPF;Nome;Nascimento;Cargo;id_local
        exemplo
        1;123.456.789-00;Maria Souza;10/05/1990;Analista;2
        id_local = 0 quando o funcionario nao tem local.
        So o id do local e gravado; o Local e remontado na leitura (assim ele nunca fica desatualizado).
    */
    private static final String rootPath = CheckPath.rootFuncionarios;

    // Create: acrescenta uma linha no final do TXT
    public static boolean createFuncionario(Funcionario funcionario){
        try (BufferedWriter Escrever = new BufferedWriter(new FileWriter(rootPath, true))){
            Escrever.write(formateToFile(funcionario));
            Escrever.newLine();
        } catch (IOException e) {
            System.out.println("Erro ao salvar no arquivo: " + rootPath);
            e.printStackTrace();
            return false;
        }
        return true;
    }

    // Read (um funcionario pelo id). Retorna null se nao existir
    public static Funcionario readFuncionario(int id_unico){
        return buscaPorId(id_unico, true);
    }

    // Igual ao readFuncionario, mas sem montar o Local.
    // O DAOLocal usa este para montar o gerente sem cair em recursao (Funcionario -> Local -> Funcionario...)
    static Funcionario readFuncionarioSemLocal(int id_unico){
        return buscaPorId(id_unico, false);
    }

    // Read (todos, ordenados pelo id)
    public static List<Funcionario> readFuncionarios(){
        List<Funcionario> funcionarios = new ArrayList<Funcionario>();
        for (String linha : lerLinhas()) {
            String[] campos = campos(linha);
            if (campos != null) {
                funcionarios.add(formateFromFile(campos, true));
            }
        }
        funcionarios.sort(Comparator.comparingInt(Funcionario::getId_unico));
        return funcionarios;
    }

    // Read: busca por NOME. Aceita so um pedaco do nome e ignora maiusculas e acentos
    // ("jose" encontra "José da Silva")
    public static List<Funcionario> readFuncionariosPorNome(String nome){
        List<Funcionario> encontrados = new ArrayList<Funcionario>();
        String busca = Arquivos.normaliza(nome);
        if (busca.isEmpty()) {
            return encontrados;
        }
        for (String linha : lerLinhas()) {
            String[] campos = campos(linha);
            if (campos != null && Arquivos.normaliza(campos[2]).contains(busca)) {
                encontrados.add(formateFromFile(campos, true));
            }
        }
        encontrados.sort(Comparator.comparingInt(Funcionario::getId_unico));
        return encontrados;
    }

    // Read: busca por CPF. Aceita com ou sem pontos e traco ("12345678900" encontra "123.456.789-00")
    public static List<Funcionario> readFuncionariosPorCpf(String cpf){
        List<Funcionario> encontrados = new ArrayList<Funcionario>();
        String busca = Arquivos.somenteDigitos(cpf);
        if (busca.isEmpty()) {
            return encontrados;
        }
        for (String linha : lerLinhas()) {
            String[] campos = campos(linha);
            if (campos != null && Arquivos.somenteDigitos(campos[1]).equals(busca)) {
                encontrados.add(formateFromFile(campos, true));
            }
        }
        encontrados.sort(Comparator.comparingInt(Funcionario::getId_unico));
        return encontrados;
    }

    // Update (so atualiza quem ja existe): reescreve o TXT trocando a linha do funcionario
    public static boolean updateFuncionario(Funcionario funcionario){
        List<String> linhas = lerLinhas();
        for (int i = 0; i < linhas.size(); i++) {
            String[] campos = campos(linhas.get(i));
            if (campos != null && Integer.parseInt(campos[0]) == funcionario.getId_unico()) {
                linhas.set(i, formateToFile(funcionario));
                return gravarLinhas(linhas);
            }
        }
        return false;
    }

    // Delete: reescreve o TXT sem a linha do funcionario
    public static boolean deleteFuncionario(int id_unico){
        List<String> linhas = lerLinhas();
        for (int i = 0; i < linhas.size(); i++) {
            String[] campos = campos(linhas.get(i));
            if (campos != null && Integer.parseInt(campos[0]) == id_unico) {
                linhas.remove(i);
                return gravarLinhas(linhas);
            }
        }
        return false;
    }

    // le todas as linhas nao vazias do TXT (lista vazia se o arquivo nao existir)
    private static List<String> lerLinhas(){
        List<String> linhas = new ArrayList<String>();
        if (!new File(rootPath).isFile()) {
            return linhas;
        }
        try (BufferedReader Ler = new BufferedReader(new FileReader(rootPath))){
            String linha;
            while ((linha = Ler.readLine()) != null) {
                if (!linha.trim().isEmpty()) {
                    linhas.add(linha.trim());
                }
            }
        } catch (IOException e) {
            System.out.println("Erro ao ler o arquivo: " + rootPath);
            e.printStackTrace();
        }
        return linhas;
    }

    // sobrescreve o TXT inteiro com as linhas recebidas (usado no update e no delete)
    private static boolean gravarLinhas(List<String> linhas){
        try (BufferedWriter Escrever = new BufferedWriter(new FileWriter(rootPath))){
            for (String linha : linhas) {
                Escrever.write(linha);
                Escrever.newLine();
            }
        } catch (IOException e) {
            System.out.println("Erro ao salvar no arquivo: " + rootPath);
            e.printStackTrace();
            return false;
        }
        return true;
    }

    // ------------------------------------------------------------ formato do TXT

    private static Funcionario buscaPorId(int id_unico, boolean comLocal){
        for (String linha : lerLinhas()) {
            String[] campos = campos(linha);
            if (campos != null && Integer.parseInt(campos[0]) == id_unico) {
                return formateFromFile(campos, comLocal);
            }
        }
        return null;
    }

    private static String formateToFile(Funcionario f) {
        int id_local = (f.getLocal() == null) ? 0 : f.getLocal().getId_unico();
        return  f.getId_unico()+";"+
                Arquivos.limpa(f.getCPF())+";"+
                Arquivos.limpa(f.getNome())+";"+
                Arquivos.limpa(f.getNascimento())+";"+
                Arquivos.limpa(f.getCargo())+";"+
                id_local;
    }

    // separa a linha em campos. Linha mal formada vira null (e e ignorada)
    private static String[] campos(String linha) {
        String[] campos = linha.split(";", -1);
        if (campos.length != 6) {
            return null;
        }
        try {
            Integer.parseInt(campos[0]);
            Integer.parseInt(campos[5]);
        } catch (NumberFormatException e) {
            return null;
        }
        return campos;
    }

    private static Funcionario formateFromFile(String[] campos, boolean comLocal) {
        Funcionario f = new Funcionario(campos[1], campos[2], campos[3], campos[4], Integer.parseInt(campos[0]));
        int id_local = Integer.parseInt(campos[5]);
        if (comLocal && id_local != 0) {
            f.setLocal(DAOLocal.readLocal(id_local)); // null se o local foi apagado
        }
        return f;
    }
}
