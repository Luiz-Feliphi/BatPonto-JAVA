package DAOClasses;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class CheckPath {
    // Aqui ficam todos os caminhos do "banco" em TXT
    //   TxtDB/
    //     funcionarios/   -> 1.dat, 2.dat ...
    //     locais/         -> 1.dat, 2.dat ...
    //     ids/            -> idfuncionarios.txt, idlocais.txt, idhistorico.txt (ultimo id usado)
    //     dblHistorico.txt -> uma linha por batimento de ponto
    public static final String root = resolverDiretorioDados().toString() + File.separator;
    public static final String rootIds = root + "ids" + File.separator;
    public static final String rootFuncionarios = root + "dblFuncionarios.txt";
    public static final String rootLocais = root + "dblLocais.txt";
    private static final String rootHistorico = root + "dblHistorico.txt";

    public static String getPath(){ // Aqui é um constructo a chave de ignição aqui realmente precisamos declarar o nome dele como o nome da classe
        inicializer();
        return rootHistorico;
    }

    // cria as pastas e arquivos que ainda nao existem, sem apagar nada
    public static void inicializer(){
        try {
            File dirIds = new File(rootIds);
            if (!dirIds.exists()) {
                dirIds.mkdirs(); // cria tambem a pasta TxtDB
                System.out.println("PASTA " + rootIds + " CRIADA");
            }
            String[] arquivos = {rootFuncionarios, rootLocais, rootHistorico};
            for (String caminho : arquivos) {
                File arquivo = new File(caminho);
                if (!arquivo.exists()) {
                    arquivo.createNewFile();
                }
            }
        } catch (IOException e) {
            System.err.println("Erro ao criar a pasta ou o arquivo: " + e.getMessage());
            e.printStackTrace();
        }
        Arquivos.criaIdSeNecessario("funcionarios");
        Arquivos.criaIdSeNecessario("locais");
        Arquivos.criaIdSeNecessario("historico");
        Arquivos.sincronizaId("funcionarios", rootFuncionarios);
        Arquivos.sincronizaId("locais", rootLocais);
        Arquivos.sincronizaId("historico", rootHistorico);
    }

    private static Path resolverDiretorioDados() {
        Path raizProjeto = null;
        try {
            Path localDasClasses = Paths.get(CheckPath.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            raizProjeto = encontrarRaizProjeto(localDasClasses);
        } catch (URISyntaxException e) {
            System.err.println("Nao foi possivel localizar a pasta das classes: " + e.getMessage());
        }

        if (raizProjeto == null) {
            raizProjeto = encontrarRaizProjeto(Paths.get(System.getProperty("user.dir")));
        }
        if (raizProjeto == null) {
            raizProjeto = Paths.get(System.getProperty("user.dir")).toAbsolutePath().normalize();
        }
        return raizProjeto.resolve("src").resolve("main").resolve("java").resolve("TxtDB");
    }

    private static Path encontrarRaizProjeto(Path inicio) {
        Path caminho = inicio.toAbsolutePath().normalize();
        if (!Files.isDirectory(caminho)) {
            caminho = caminho.getParent();
        }
        while (caminho != null) {
            if (Files.isDirectory(caminho.resolve("src").resolve("main").resolve("java"))) {
                return caminho;
            }
            caminho = caminho.getParent();
        }
        return null;
    }

    // apaga TUDO que esta em TxtDB e recria do zero com os ids zerados
    public static void resetar(){
        File dir = new File(root);
        if (dir.isDirectory()) {
            if (excluirDiretorio(dir)) {
                System.out.println(dir.getName() + " - Excluido com sucesso!");
            } else {
                System.out.println("Falha na exclusao de " + dir.getName());
            }
        }
        inicializer();
    }

    private static boolean excluirDiretorio(File dir) {
        if (dir.isDirectory()) {
            String[] arquivos = dir.list();
            if (arquivos != null) {
                for (String nome : arquivos) {
                    if (!excluirDiretorio(new File(dir, nome))) {
                        System.out.println("Nao pode ser excluido: " + nome);
                        return false;
                    }
                }
            }
        }
        return dir.delete();
    }
}
