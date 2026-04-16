package com.example.gerenciadorcontatos;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.List;

public class ContatoAdapter extends ArrayAdapter<Contato> {
    public ContatoAdapter(Context context, List<Contato> contatos) {
        super(context, 0, contatos);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = LayoutInflater.from(getContext()).inflate(R.layout.item_contato, parent, false);
        }

        Contato contato = getItem(position);
        TextView textNome = view.findViewById(R.id.textNome);
        TextView textTelefoneEmail = view.findViewById(R.id.textTelefoneEmail);
        TextView textCategoriaCidade = view.findViewById(R.id.textCategoriaCidade);

        if (contato != null) {
            String favorito = contato.isFavorito() ? " *" : "";
            textNome.setText(contato.getNome() + favorito);
            textTelefoneEmail.setText(contato.getTelefone() + " | " + contato.getEmail());
            textCategoriaCidade.setText(contato.getCategoria() + " | " + contato.getCidade());
        }

        return view;
    }
}
