package DAOClasses;

import ModelClasses.criaRegistro.Local;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class DAOLocal {
    /*
        Os locais ficam no TXT (TxtDB/dblLocais.txt), uma linha por local:
        id_unico;setor;endereco;id_gerente
        exemplo
        2;Financeiro;Rua A, 100;1
        id_gerente = 0 quando o local nao tem gerente.
    */
    private static final String rootPath = CheckPath.rootLocais;

    // Create: acrescenta uma linha no final do TXT
    public static boolean createLocal(Local local){
        try (BufferedWriter Escrever = new BufferedWriter(new FileWriter(rootPath, true))){
            Escrever.write(formateToFile(local));
            Escrever.newLine();
        } catch (IOException e) {
            System.out.println("Erro ao salvar no arquivo: " + rootPath);
            e.printStackTrace();
            return false;
        }
        return true;
    }

    // Read (um local pelo id). Retorna null se nao existir
    public static Local readLocal(int id_unico){
        for (String linha : lerLinhas()) {
            String[] campos = campos(linha);
            if (campos != null && Integer.parseInt(campos[0]) == id_unico) {
                return formateFromFile(campos);
            }
        }
        return null;
    }

    // Read (todos, ordenados pelo id)
    public static List<Local> readLocais(){
        List<Local> locais = new ArrayList<Local>();
        for (String linha : lerLinhas()) {
            String[] campos = campos(linha);
            if (campos != null) {
                locais.add(formateFromFile(campos));
            }
        }
        locais.sort(Comparator.comparingInt(Local::getId_unico));
        return locais;
    }

    // Update (so atualiza quem ja existe): reescreve o TXT trocando a linha do local
    public static boolean updateLocal(Local local){
        List<String> linhas = lerLinhas();
        for (int i = 0; i < linhas.size(); i++) {
            String[] campos = campos(linhas.get(i));
            if (campos != null && Integer.parseInt(campos[0]) == local.getId_unico()) {
                linhas.set(i, formateToFile(local));
                return gravarLinhas(linhas);
            }
        }
        return false;
    }

    // Delete: reescreve o TXT sem a linha do local
    public static boolean deleteLocal(int id_unico){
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

    private static String formateToFile(Local l) {
        int id_gerente = (l.getFuncionario() == null) ? 0 : l.getFuncionario().getId_unico();
        return  l.getId_unico()+";"+
                Arquivos.limpa(l.getSetor())+";"+
                Arquivos.limpa(l.getEndereco())+";"+
                id_gerente;
    }

    // separa a linha em campos. Linha mal formada vira null (e e ignorada)
    private static String[] campos(String linha) {
        String[] campos = linha.split(";", -1);
        if (campos.length != 4) {
            return null;
        }
        try {
            Integer.parseInt(campos[0]);
            Integer.parseInt(campos[3]);
        } catch (NumberFormatException e) {
            return null;
        }
        return campos;
    }

    private static Local formateFromFile(String[] campos) {
        Local l = new Local();
        l.setId_unico(Integer.parseInt(campos[0]));
        l.setSetor(campos[1]);
        l.setEndereco(campos[2]);
        int id_gerente = Integer.parseInt(campos[3]);
        if (id_gerente != 0) {
            // gerente sem o Local dele, para nao entrar em recursao. null se o gerente foi apagado
            l.setFuncionario(DAOFuncionario.readFuncionarioSemLocal(id_gerente));
        }
        return l;
    }
}
