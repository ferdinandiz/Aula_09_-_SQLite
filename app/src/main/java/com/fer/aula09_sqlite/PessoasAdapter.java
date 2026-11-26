package com.fer.aula09_sqlite;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.fer.aula09_sqlite.databinding.ItemPessoaBinding;

import java.util.ArrayList;
import java.util.List;

public class PessoasAdapter extends RecyclerView.Adapter<PessoasAdapter.PessoasViewHolder> {
    private final List<Pessoas> pessoas = new ArrayList<>();
    private final AoClicarPessoa aoClicarPessoa;

    public interface AoClicarPessoa{
        void aoClicar(Pessoas pessoa);
    }

    public PessoasAdapter(AoClicarPessoa aoClicarPessoa){
        this.aoClicarPessoa = aoClicarPessoa;
    }

    @NonNull
    @Override
    public PessoasViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPessoaBinding binding = ItemPessoaBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent, false
        );
        return new PessoasViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull PessoasViewHolder holder, int position) {
        Pessoas pessoa = pessoas.get(position);
        holder.binding.txtNomePessoa.setText(pessoa.getNome());
        String telefone = pessoa.getTel();
        if(telefone == null || telefone.isEmpty()){
            telefone = holder.itemView.getContext().getString(R.string.sem_telefone);
        }
        holder.binding.txtDetalhesPessoa.setText(telefone);
        holder.itemView.setOnClickListener(
                view -> aoClicarPessoa.aoClicar(pessoa)
        );
    }

    @Override
    public int getItemCount() {
        return pessoas.size();
    }

    public void atualizarLista(List<Pessoas> novosDados) {
        pessoas.clear();
        pessoas.addAll(novosDados);
        notifyDataSetChanged();
    }

    static class PessoasViewHolder extends RecyclerView.ViewHolder{
        final ItemPessoaBinding binding;

        public PessoasViewHolder( ItemPessoaBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

}
