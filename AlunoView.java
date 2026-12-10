package Boundary;

import Control.AlunoControl;
import Entity.Aluno;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javafx.application.Application;
import javafx.beans.binding.Bindings;
import javafx.beans.property.LongProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.converter.LocalDateStringConverter;
import javafx.util.converter.NumberStringConverter;

public class AlunoView extends Application {

    private AlunoControl control = new AlunoControl();
    private ObservableList<Aluno> lista = FXCollections.observableArrayList();

    // Properties da tela (o que os TextFields vão refletir)
    private LongProperty idProperty = new SimpleLongProperty(0);
    private StringProperty raProperty = new SimpleStringProperty("");
    private StringProperty nomeProperty = new SimpleStringProperty("");
    private ObjectProperty<LocalDate> nascimentoProperty = new SimpleObjectProperty<>(LocalDate.now());

    private TextField txtId = new TextField();
    private TextField txtRa = new TextField();
    private TextField txtNome = new TextField();
    private TextField txtNascimento = new TextField();

    private Button btnAtualizar = new Button("Atualizar");
    private Button btnExcluir = new Button("Excluir");
    private Button btnAdicionar = new Button("Adicionar");
    private Button btnPesquisar = new Button("Pesquisar");

    private TableView<Aluno> table = new TableView<>();

    // Tela -> Entity
    public Aluno boundaryToEntity() {
        Aluno a = new Aluno();
        a.setId(idProperty.get());
        a.setRa(raProperty.get());
        a.setNome(nomeProperty.get());
        a.setNascimento(nascimentoProperty.get());
        return a;
    }

    // Entity -> Tela
    public void entityToBoundary(Aluno a) {
        if (a != null) {
            idProperty.set(a.getId());
            raProperty.set(a.getRa());
            nomeProperty.set(a.getNome());
            nascimentoProperty.set(a.getNascimento());
        }
    }

    // Limpa os campos
    public void limpar() {
        idProperty.set(0);
        raProperty.set("");
        nomeProperty.set("");
        nascimentoProperty.set(LocalDate.now());
    }

    @Override
    public void start(Stage stage) {
        // Binding: TextField <-> Property
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        Bindings.bindBidirectional(txtId.textProperty(), idProperty, new NumberStringConverter());
        Bindings.bindBidirectional(txtRa.textProperty(), raProperty);
        Bindings.bindBidirectional(txtNome.textProperty(), nomeProperty);
        Bindings.bindBidirectional(txtNascimento.textProperty(), nascimentoProperty,
                new LocalDateStringConverter(dtf, dtf));

        // Formulário
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(5);
        form.addRow(0, new Label("Id:"), txtId);
        form.addRow(1, new Label("Ra:"), txtRa);
        form.addRow(2, new Label("Nome:"), txtNome);
        form.addRow(3, new Label("Nascimento:"), txtNascimento);

        HBox botoes = new HBox(10, btnAdicionar, btnPesquisar, btnAtualizar, btnExcluir);
        // Tabela
        TableColumn<Aluno, Long> colId = new TableColumn<>("Id");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        TableColumn<Aluno, String> colRa = new TableColumn<>("Ra");
        colRa.setCellValueFactory(new PropertyValueFactory<>("ra"));
        TableColumn<Aluno, String> colNome = new TableColumn<>("Nome");
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        TableColumn<Aluno, LocalDate> colNasc = new TableColumn<>("Nascimento");
        colNasc.setCellValueFactory(new PropertyValueFactory<>("nascimento"));

        table.getColumns().addAll(colId, colRa, colNome, colNasc);
        table.setPlaceholder(new Label("Não há conteúdo na tabela"));
        table.setItems(lista);

        // Botões
        btnAdicionar.setOnAction(e -> {
            Aluno a = boundaryToEntity();
            control.criar(a);
            lista.add(a);
            limpar();
        });

        btnPesquisar.setOnAction(e -> {
            Aluno a = control.procuraPorRa(raProperty.get());
            entityToBoundary(a);
        });

        btnAtualizar.setOnAction(e -> {
            int i = (int) idProperty.get();
            Aluno antigo = null;
            for (Aluno a : lista) {
                if (a.getId() == i) {
                    antigo = a;
                    break;
                }
            }
            if (antigo != null) {
                Aluno novo = boundaryToEntity();
                if (control.atualizar(i, novo)) {
                    lista.set(lista.indexOf(antigo), novo);
                    limpar();
                }
            }
        });

        btnExcluir.setOnAction(e -> {
            String ra = raProperty.get();
            Aluno a = control.procuraPorRa(ra);
            if (a != null && control.excluir(ra)) {
                lista.remove(a);
                limpar();
            }
        });

        // Clicar numa linha da tabela preenche os campos
        table.getSelectionModel().selectedItemProperty().addListener((obs, antigo, selecionado) -> {
            if (selecionado != null) {
                entityToBoundary(selecionado);

            }
        });

        VBox root = new VBox(10, form, botoes, table);
        root.setPadding(new Insets(10));

        stage.setScene(new Scene(root, 500, 400));
        stage.setTitle("Gestão de Alunos");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}