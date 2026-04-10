package com.example.contatospessoais;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.contatospessoais.adapter.ContatoAdapter;
import com.example.contatospessoais.db.DatabaseHelper;
import com.example.contatospessoais.model.Contato;

import java.util.ArrayList;
import java.util.liost

public class MainActivity extends AppCompatActivity {

    private EditText edtNome, edtTelefone, edtEmail, edtCidade;
    private Spinner spinnerCategoria, spinnerFiltro;
    private CheckBox chkFavorito;
    private Button btnSalvar, btnLimpar;
    private ListView listViewContatos;

    private DatabaseHelper databaseHelper;
    private List<Contato> listaContatos;
    private ContatoAdapter contatoAdapter;
    private int contatoSelecionadoId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inicializarComponentes();
        configurarSpinners();

        databaseHelper = new DatabaseHelper(this);
        carregarContatos();

        btnSalvar.setOnClickListener(v -> salvarOuAtualizarContato());
        btnLimpar.setOnClickListener(v -> limparCampos());

        spinnerFiltro.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                carregarContatos();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        listViewContatos.setOnItemClickListener((parent, view, position, id) -> carregarContatoParaEdicao(listaContatos.get(position)));

        listViewContatos.setOnItemLongClickListener((parent, view, position, id) -> {
            Contato contato = listaContatos.get(position);
            confirmarExclusao(contato);
            return true;
        });
    }

    private void inicializarComponentes() {
        edtNome = findViewById(R.id.edtNome);
        edtTelefone = findViewById(R.id.edtTelefone);
        edtEmail = findViewById(R.id.edtEmail);
        edtCidade = findViewById(R.id.edtCidade);
        spinnerCategoria = findViewById(R.id.spinnerCategoria);
        spinnerFiltro = findViewById(R.id.spinnerFiltro);
        chkFavorito = findViewById(R.id.chkFavorito);
        btnSalvar = findViewById(R.id.btnSalvar);
        btnLimpar = findViewById(R.id.btnLimpar);
        listViewContatos = findViewById(R.id.listViewContatos);
    }

    private void configurarSpinners() {
        String[] categorias = {"Família", "Amigos", "Trabalho", "Outros"};
        String[] filtros = {"Todas", "Família", "Amigos", "Trabalho", "Outros"};

        ArrayAdapter<String> categoriaAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categorias);
        categoriaAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategoria.setAdapter(categoriaAdapter);

        ArrayAdapter<String> filtroAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, filtros);
        filtroAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFiltro.setAdapter(filtroAdapter);
    }

    private void salvarOuAtualizarContato() {
        String nome = edtNome.getText().toString().trim();
        String telefone = edtTelefone.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String categoria = spinnerCategoria.getSelectedItem().toString();
        String cidade = edtCidade.getText().toString().trim();
        boolean favorito = chkFavorito.isChecked();

        if (!validarCampos(nome, telefone, email)) {
            return;
        }

        Contato contato = new Contato();
        contato.setNome(nome);
        contato.setTelefone(telefone);
        contato.setEmail(email);
        contato.setCategoria(categoria);
        contato.setCidade(cidade);
        contato.setFavorito(favorito);

        if (contatoSelecionadoId == -1) {
            databaseHelper.inserirContato(contato);
            Toast.makeText(this, "Contato salvo com sucesso!", Toast.LENGTH_SHORT).show();
        } else {
            contato.setId(contatoSelecionadoId);
            databaseHelper.atualizarContato(contato);
            Toast.makeText(this, "Contato atualizado com sucesso!", Toast.LENGTH_SHORT).show();
        }

        limparCampos();
        carregarContatos();
    }

    private boolean validarCampos(String nome, String telefone, String email) {
        if (TextUtils.isEmpty(nome)) {
            edtNome.setError("O nome é obrigatório");
            edtNome.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(telefone)) {
            edtTelefone.setError("O telefone é obrigatório");
            edtTelefone.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(email)) {
            edtEmail.setError("O e-mail é obrigatório");
            edtEmail.requestFocus();
            return false;
        }

        return true;
    }

    private void carregarContatos() {
        String categoriaFiltro = spinnerFiltro.getSelectedItem() != null
                ? spinnerFiltro.getSelectedItem().toString()
                : "Todas";

        listaContatos = new ArrayList<>(databaseHelper.listarContatos(categoriaFiltro));
        contatoAdapter = new ContatoAdapter(this, listaContatos);
        listViewContatos.setAdapter(contatoAdapter);
    }

    private void carregarContatoParaEdicao(Contato contato) {
        contatoSelecionadoId = contato.getId();
        edtNome.setText(contato.getNome());
        edtTelefone.setText(contato.getTelefone());
        edtEmail.setText(contato.getEmail());
        edtCidade.setText(contato.getCidade());
        chkFavorito.setChecked(contato.isFavorito());

        setSpinnerSelection(spinnerCategoria, contato.getCategoria());
        btnSalvar.setText("Atualizar");
        Toast.makeText(this, "Contato carregado para edição", Toast.LENGTH_SHORT).show();
    }

    private void confirmarExclusao(Contato contato) {
        new AlertDialog.Builder(this)
                .setTitle("Excluir contato")
                .setMessage("Deseja excluir o contato " + contato.getNome() + "?")
                .setPositiveButton("Sim", (dialog, which) -> {
                    databaseHelper.excluirContato(contato.getId());
                    if (contato.getId() == contatoSelecionadoId) {
                        limparCampos();
                    }
                    carregarContatos();
                    Toast.makeText(this, "Contato excluído com sucesso!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Não", null)
                .show();
    }

    private void limparCampos() {
        edtNome.setText("");
        edtTelefone.setText("");
        edtEmail.setText("");
        edtCidade.setText("");
        chkFavorito.setChecked(false);
        spinnerCategoria.setSelection(0);
        contatoSelecionadoId = -1;
        btnSalvar.setText("Salvar");
    }

    private void setSpinnerSelection(Spinner spinner, String value) {
        ArrayAdapter<String> adapter = (ArrayAdapter<String>) spinner.getAdapter();
        for (int i = 0; i < adapter.getCount(); i++) {
            if (adapter.getItem(i).equals(value)) {
                spinner.setSelection(i);
                break;
            }
        }
    }
}
