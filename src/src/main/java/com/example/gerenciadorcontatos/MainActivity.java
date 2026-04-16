package com.example.gerenciadorcontatos;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MainActivity extends Activity {
    private static final List<String> CATEGORIAS = Arrays.asList("Familia", "Amigos", "Trabalho", "Outros");
    private static final List<String> FILTROS = Arrays.asList("Todas", "Familia", "Amigos", "Trabalho", "Outros");

    private EditText editNome;
    private EditText editTelefone;
    private EditText editEmail;
    private EditText editCidade;
    private Spinner spinnerCategoria;
    private Spinner spinnerFiltro;
    private CheckBox checkFavorito;
    private Button btnSalvar;
    private Button btnLimpar;
    private ListView listContatos;

    private ContatoDbHelper dbHelper;
    private ContatoAdapter contatoAdapter;
    private final List<Contato> contatos = new ArrayList<>();
    private long contatoEmEdicaoId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        iniciarViews();
        configurarSpinners();
        configurarLista();
        configurarBotoes();

        dbHelper = new ContatoDbHelper(this);
        carregarContatos();
    }

    private void iniciarViews() {
        editNome = findViewById(R.id.editNome);
        editTelefone = findViewById(R.id.editTelefone);
        editEmail = findViewById(R.id.editEmail);
        editCidade = findViewById(R.id.editCidade);
        spinnerCategoria = findViewById(R.id.spinnerCategoria);
        spinnerFiltro = findViewById(R.id.spinnerFiltro);
        checkFavorito = findViewById(R.id.checkFavorito);
        btnSalvar = findViewById(R.id.btnSalvar);
        btnLimpar = findViewById(R.id.btnLimpar);
        listContatos = findViewById(R.id.listContatos);
    }

    private void configurarSpinners() {
        ArrayAdapter<String> categoriaAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                CATEGORIAS
        );
        categoriaAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategoria.setAdapter(categoriaAdapter);

        ArrayAdapter<String> filtroAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                FILTROS
        );
        filtroAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFiltro.setAdapter(filtroAdapter);
        spinnerFiltro.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (dbHelper != null) {
                    carregarContatos();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void configurarLista() {
        contatoAdapter = new ContatoAdapter(this, contatos);
        listContatos.setAdapter(contatoAdapter);

        listContatos.setOnItemClickListener((parent, view, position, id) -> {
            Contato contato = contatos.get(position);
            carregarContatoParaEdicao(contato);
        });

        listContatos.setOnItemLongClickListener((parent, view, position, id) -> {
            Contato contato = contatos.get(position);
            confirmarExclusao(contato);
            return true;
        });
    }

    private void configurarBotoes() {
        btnSalvar.setOnClickListener(v -> salvarContato());
        btnLimpar.setOnClickListener(v -> limparCampos());
    }

    private void salvarContato() {
        String nome = editNome.getText().toString().trim();
        String telefone = editTelefone.getText().toString().trim();
        String email = editEmail.getText().toString().trim();
        String categoria = spinnerCategoria.getSelectedItem().toString();
        String cidade = editCidade.getText().toString().trim();
        boolean favorito = checkFavorito.isChecked();

        if (!validarCampos(nome, telefone, email)) {
            return;
        }

        Contato contato = new Contato(contatoEmEdicaoId, nome, telefone, email, categoria, cidade, favorito);
        if (contatoEmEdicaoId == -1) {
            long resultado = dbHelper.inserirContato(contato);
            if (resultado > 0) {
                Toast.makeText(this, "Contato cadastrado com sucesso.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Nao foi possivel cadastrar o contato.", Toast.LENGTH_SHORT).show();
                return;
            }
        } else {
            int resultado = dbHelper.atualizarContato(contato);
            if (resultado > 0) {
                Toast.makeText(this, "Contato atualizado com sucesso.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Nao foi possivel atualizar o contato.", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        limparCampos();
        carregarContatos();
    }

    private boolean validarCampos(String nome, String telefone, String email) {
        if (nome.isEmpty()) {
            editNome.requestFocus();
            editNome.setError("Informe o nome.");
            Toast.makeText(this, "O nome nao pode estar vazio.", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (telefone.isEmpty()) {
            editTelefone.requestFocus();
            editTelefone.setError("Informe o telefone.");
            Toast.makeText(this, "O telefone nao pode estar vazio.", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (email.isEmpty()) {
            editEmail.requestFocus();
            editEmail.setError("Informe o e-mail.");
            Toast.makeText(this, "O e-mail nao pode estar vazio.", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private void carregarContatos() {
        String filtro = spinnerFiltro.getSelectedItem().toString();
        contatos.clear();
        contatos.addAll(dbHelper.listarContatos(filtro));
        contatoAdapter.notifyDataSetChanged();
    }

    private void carregarContatoParaEdicao(Contato contato) {
        contatoEmEdicaoId = contato.getId();
        editNome.setText(contato.getNome());
        editTelefone.setText(contato.getTelefone());
        editEmail.setText(contato.getEmail());
        editCidade.setText(contato.getCidade());
        checkFavorito.setChecked(contato.isFavorito());
        int categoriaIndex = CATEGORIAS.indexOf(contato.getCategoria());
        spinnerCategoria.setSelection(categoriaIndex >= 0 ? categoriaIndex : 0);
        btnSalvar.setText("Atualizar");
        Toast.makeText(this, "Contato carregado para edicao.", Toast.LENGTH_SHORT).show();
    }

    private void confirmarExclusao(Contato contato) {
        new AlertDialog.Builder(this)
                .setTitle("Excluir contato")
                .setMessage("Deseja excluir " + contato.getNome() + "?")
                .setPositiveButton("Excluir", (dialog, which) -> {
                    int resultado = dbHelper.excluirContato(contato.getId());
                    if (resultado > 0) {
                        Toast.makeText(this, "Contato excluido.", Toast.LENGTH_SHORT).show();
                        if (contatoEmEdicaoId == contato.getId()) {
                            limparCampos();
                        }
                        carregarContatos();
                    } else {
                        Toast.makeText(this, "Nao foi possivel excluir o contato.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void limparCampos() {
        contatoEmEdicaoId = -1;
        editNome.setText("");
        editTelefone.setText("");
        editEmail.setText("");
        editCidade.setText("");
        spinnerCategoria.setSelection(0);
        checkFavorito.setChecked(false);
        btnSalvar.setText("Salvar");
        editNome.requestFocus();
    }

    @Override
    protected void onDestroy() {
        if (dbHelper != null) {
            dbHelper.close();
        }
        super.onDestroy();
    }
}
