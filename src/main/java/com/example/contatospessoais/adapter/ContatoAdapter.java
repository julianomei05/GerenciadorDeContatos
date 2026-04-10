package com.example.contatospessoais.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.contatospessoais.R;
import com.example.contatospessoais.model.Contato;

import java.util.List;

public class ContatoAdapter extends ArrayAdapter<Contato> {

    public ContatoAdapter(@NonNull Context context, @NonNull List<Contato> contatos) {
        super(context, 0, contatos);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_contato, parent, false);
        }

        Contato contato = getItem(position);

        TextView txtNome = convertView.findViewById(R.id.txtNome);
        TextView txtTelefone = convertView.findViewById(R.id.txtTelefone);
        TextView txtEmail = convertView.findViewById(R.id.txtEmail);
        TextView txtCategoriaCidade = convertView.findViewById(R.id.txtCategoriaCidade);
        TextView txtFavorito = convertView.findViewById(R.id.txtFavorito);

        if (contato != null) {
            txtNome.setText(contato.getNome());
            txtTelefone.setText("Telefone: " + contato.getTelefone());
            txtEmail.setText("E-mail: " + contato.getEmail());
            txtCategoriaCidade.setText("Categoria: " + contato.getCategoria() + " | Cidade: " + contato.getCidade());
            txtFavorito.setVisibility(contato.isFavorito() ? View.VISIBLE : View.GONE);
        }

        return convertView;
    }
}
