package com.fer.aula09_sqlite;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;

import com.fer.aula09_sqlite.databinding.ActivityMainBinding;

public class MainActivity extends Activity {

    private ActivityMainBinding binding;
    private PessoasDatabase banco;
    private PessoasAdapter adapter;
    private Long codigoSelecionado = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        banco = new PessoasDatabase(this);

        adapter = new PessoasAdapter(pessoa -> {
            codigoSelecionado = pessoa.getCod();
            preencherCampos(pessoa);

            Intent intent = new Intent(this, EditarPessoaActivity.class);
            intent.putExtra(EditarPessoaActivity.EXTRA_COD, pessoa.getCod());
            startActivity(intent);
        });
        binding.recyclerPessoas.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerPessoas.setAdapter(adapter);

        binding.btnLimpar.setOnClickListener(v -> limparCampos());
        binding.btnSalvar.setOnClickListener(v -> salvarPessoa());
        binding.btnExcluir.setOnClickListener(v -> confirmarExclusao());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (banco == null) return;

        carregarPessoas();
        if (codigoSelecionado != null) {
            Pessoas atualizada = banco.buscarPessoa(codigoSelecionado);
            if (atualizada == null) {
                limparCampos();
            } else {
                preencherCampos(atualizada);
            }
        }
    }

    private void carregarPessoas() {
        adapter.atualizarLista(banco.listarPessoas());
        binding.txtListaVazia.setVisibility(
                adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
    }

    private void salvarPessoa() {
        String nome = binding.edNome.getText().toString().trim();
        String tel = binding.edTel.getText().toString().trim();
        String email = binding.edEmail.getText().toString().trim();

        if (nome.isEmpty()) {
            binding.edNome.setError(getString(R.string.erro_nome));
            binding.edNome.requestFocus();
            return;
        }
        if (!email.isEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.edEmail.setError(getString(R.string.erro_email));
            binding.edEmail.requestFocus();
            return;
        }

        if (codigoSelecionado == null) {
            long codigo = banco.inserirPessoa(new Pessoas(nome, tel, email));
            if (codigo == -1) {
                avisar(R.string.erro_salvar);
                return;
            }
            avisar(R.string.sucesso_cadastro);
        } else {
            Pessoas pessoa = new Pessoas(codigoSelecionado, nome, tel, email);
            if (banco.atualizarPessoa(pessoa) == 0) {
                avisar(R.string.erro_salvar);
                return;
            }
            avisar(R.string.sucesso_atualizacao);
        }

        limparCampos();
        carregarPessoas();
    }

    private void confirmarExclusao() {
        if (codigoSelecionado == null) {
            avisar(R.string.selecione_para_excluir);
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.confirmar_exclusao_titulo)
                .setMessage(R.string.confirmar_exclusao_mensagem)
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(R.string.excluir, (dialog, which) -> {
                    if (banco.apagarPessoa(codigoSelecionado) > 0) {
                        avisar(R.string.sucesso_exclusao);
                        limparCampos();
                        carregarPessoas();
                    } else {
                        avisar(R.string.erro_excluir);
                    }
                })
                .show();
    }

    private void preencherCampos(Pessoas pessoa) {
        codigoSelecionado = pessoa.getCod();
        binding.edCod.setText(String.valueOf(pessoa.getCod()));
        binding.edNome.setText(pessoa.getNome());
        binding.edTel.setText(pessoa.getTel());
        binding.edEmail.setText(pessoa.getEmail());
    }

    private void limparCampos() {
        codigoSelecionado = null;
        binding.edCod.setText("");
        binding.edNome.setText("");
        binding.edTel.setText("");
        binding.edEmail.setText("");
        binding.edNome.requestFocus();
    }

    private void avisar(int mensagem) {
        Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        if (banco != null) banco.close();
        super.onDestroy();
    }
}