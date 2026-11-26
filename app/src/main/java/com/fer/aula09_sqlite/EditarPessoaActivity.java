package com.fer.aula09_sqlite;

import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.fer.aula09_sqlite.databinding.ActivityPessoaEditarBinding;

public class EditarPessoaActivity extends AppCompatActivity {
    public static final String EXTRA_COD = "com.fer.aula09_sqlite.CODIGO";
    private ActivityPessoaEditarBinding binding;
    private PessoasDatabase banco;
    private long codigo;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPessoaEditarBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        banco = new PessoasDatabase(this);
        codigo = getIntent().getLongExtra(EXTRA_COD, -1);

        if(codigo == -1 || !carregarPessoa()){
            avisar(R.string.pessoa_nao_encontrada);
            finish();
            return;
        }

        binding.btnVoltar.setOnClickListener(view -> {
            finish();
        });

        binding.btnSalvarEdicao.setOnClickListener(view -> {
            salvarAlteracao();
        });

        binding.btnExcluirEdicao.setOnClickListener(view -> {
            confirmarExclusao();
        });

    }

    private void salvarAlteracao() {
        String nome = binding.edNome.getText().toString().trim();
        String telefone = binding.edTel.getText().toString().trim();
        String email = binding.edEmail.getText().toString().trim();

        if(nome.isEmpty()){
            binding.edNome.setError(getString(R.string.erro_nome));
            binding.edNome.requestFocus();
            return;
        }

        if(!email.isEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()){
            binding.edEmail.setError(getString(R.string.erro_email));
            binding.edEmail.requestFocus();
            return;
        }
        Pessoas pessoa = new Pessoas(codigo,nome,telefone,email);
        if(banco.atualizarPessoa(pessoa) >0){
            avisar(R.string.sucesso_atualizacao);
            finish();
        } else {
            avisar(R.string.erro_salvar);
        }
    }

    private void confirmarExclusao() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirmar_exclusao_titulo)
                .setMessage(R.string.confirmar_exclusao_mensagem)
                .setNegativeButton(R.string.cancelar,null)
                .setPositiveButton(R.string.excluir, (dialogInterface, i) -> {
                    if(banco.apagarPessoa(codigo) > 0){
                        avisar(R.string.sucesso_exclusao);
                        finish();
                    } else {
                        avisar(R.string.erro_excluir);
                    }
                }).show();
    }

    private boolean carregarPessoa() {
        Pessoas pessoa = banco.buscarPessoa(codigo);
        if(pessoa == null) return false;
        binding.edCod.setText(String.valueOf(pessoa.getCod()));
        binding.edNome.setText(pessoa.getNome());
        binding.edEmail.setText(pessoa.getEmail());
        binding.edTel.setText(pessoa.getTel());
        return true;
    }

    private void avisar(int mensagem) {
        Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        if(banco != null) banco.close();
        super.onDestroy();
    }
}
