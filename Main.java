import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        EscalacaoDAO dao = new EscalacaoDAO();
        DateTimeFormatter fmtData = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter fmtDataHora = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        int opcao = -1;
        while (opcao != 0) {
            System.out.println("\n========= SISTEMA DE ESCALAÇÃO =========");
            System.out.println("1. Cadastrar Treinador");
            System.out.println("2. Cadastrar Time");
            System.out.println("3. Cadastrar Jogador");
            System.out.println("4. Criar Partida e Escalação");
            System.out.println("5. Consultar Escalação no Banco");
            System.out.println("0. Sair");
            System.out.print("Escolha uma opção: ");
            opcao = Integer.parseInt(sc.nextLine());

            try {
                switch (opcao) {
                    case 1 -> {
                        System.out.print("Nome: ");
                        String nome = sc.nextLine();
                        System.out.print("CPF: ");
                        String cpf = sc.nextLine();
                        System.out.print("Data de nascimento (dd/MM/yyyy): ");
                        LocalDate nasc = LocalDate.parse(sc.nextLine(), fmtData);
                        System.out.print("Registro CBF: ");
                        String cbf = sc.nextLine();
                        System.out.print("Esquema tático preferido: ");
                        String esquema = sc.nextLine();

                        Treinador t = new Treinador(0, nome, cpf, nasc, cbf, esquema);
                        dao.cadastrarTreinador(t);
                        System.out.println("Treinador salvo com sucesso! (ID gerado: " + t.getId() + ")");
                    }
                    case 2 -> {
                        dao.listarTreinadores();
                        System.out.print("Nome do Time: ");
                        String nomeTime = sc.nextLine();
                        System.out.print("ID do Treinador responsável: ");
                        int idTreinador = Integer.parseInt(sc.nextLine());

                        Treinador tRef = new Treinador();
                        tRef.setId(idTreinador);
                        Time time = new Time(0, nomeTime, tRef);
                        dao.cadastrarTime(time);
                        System.out.println("Time salvo com sucesso! (ID gerado: " + time.getId() + ")");
                    }
                    case 3 -> {
                        dao.listarTimes();
                        System.out.print("ID do Time do jogador: ");
                        int idTime = Integer.parseInt(sc.nextLine());
                        System.out.print("Nome: ");
                        String nome = sc.nextLine();
                        System.out.print("CPF: ");
                        String cpf = sc.nextLine();
                        System.out.print("Data de nascimento (dd/MM/yyyy): ");
                        LocalDate nasc = LocalDate.parse(sc.nextLine(), fmtData);
                        System.out.print("Número da camisa: ");
                        int camisa = Integer.parseInt(sc.nextLine());
                        System.out.print("Posição: ");
                        String posicao = sc.nextLine();

                        Jogador j = new Jogador(0, nome, cpf, nasc, camisa, posicao);
                        dao.cadastrarJogador(j, idTime);
                        System.out.println("Jogador salvo com sucesso! (ID gerado: " + j.getId() + ")");
                    }
                    case 4 -> {
                        System.out.print("Data e Hora (dd/MM/yyyy HH:mm): ");
                        LocalDateTime dataHora = LocalDateTime.parse(sc.nextLine(), fmtDataHora);
                        System.out.print("Time Adversário: ");
                        String adv = sc.nextLine();
                        System.out.print("Local: ");
                        String local = sc.nextLine();
                        Partida p = new Partida(0, dataHora, adv, local);

                        dao.listarTimes();
                        System.out.print("ID do Time que vai jogar: ");
                        int idTime = Integer.parseInt(sc.nextLine());

                        dao.listarTreinadores();
                        System.out.print("ID do Treinador da escalação: ");
                        int idTreinador = Integer.parseInt(sc.nextLine());

                        dao.listarJogadoresPorTime(idTime);
                        System.out.println("Digite os IDs dos jogadores escalados separados por vírgula (ex: 2,3,4): ");
                        String[] partes = sc.nextLine().split(",");
                        List<Integer> idsJogadores = new ArrayList<>();
                        for (String s : partes) {
                            idsJogadores.add(Integer.parseInt(s.trim()));
                        }

                        int idEsc = dao.cadastrarPartidaEEscalacao(p, idTreinador, idsJogadores);
                        System.out.println("Partida e Escalação salvas com sucesso! (ID da Escalação: " + idEsc + ")");
                    }
                    case 5 -> {
                        System.out.print("Digite o ID da Escalação para consultar: ");
                        int idEsc = Integer.parseInt(sc.nextLine());
                        Escalacao esc = dao.buscarEscalacaoPorId(idEsc);
                        if (esc != null) {
                            esc.exibirEscalacao();
                        } else {
                            System.out.println("Escalação não encontrada.");
                        }
                    }
                    case 0 -> System.out.println("Encerrando...");
                    default -> System.out.println("Opção inválida.");
                }
            } catch (Exception e) {
                System.err.println("Erro: " + e.getMessage());
            }
        }
        sc.close();
    }
}