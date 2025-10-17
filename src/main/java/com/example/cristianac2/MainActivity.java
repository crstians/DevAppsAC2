package com.example.cristianac2;

import android.database.Cursor;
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

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private EditText etTitulo, etDiretor, etAno;
    private Spinner spinnerGenero, spinnerNota, spinnerFiltroGenero;
    private CheckBox cbVistoCinema;
    private Button btnSalvar;
    private ListView listViewFilmes;

    private FilmeDbHelper dbHelper;
    private ArrayAdapter<String> adapter;
    private ArrayList<String> listaFilmesDisplay;
    private ArrayList<Long> listaFilmesIds;

    private long idEmEdicao = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new FilmeDbHelper(this);

        etTitulo = findViewById(R.id.etTitulo);
        etDiretor = findViewById(R.id.etDiretor);
        etAno = findViewById(R.id.etAno);
        spinnerGenero = findViewById(R.id.spinnerGenero);
        spinnerNota = findViewById(R.id.spinnerNota);
        cbVistoCinema = findViewById(R.id.cbVistoCinema);
        btnSalvar = findViewById(R.id.btnSalvar);
        listViewFilmes = findViewById(R.id.listViewFilmes);
        spinnerFiltroGenero = findViewById(R.id.spinnerFiltroGenero);

        listaFilmesDisplay = new ArrayList<>();
        listaFilmesIds = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listaFilmesDisplay);
        listViewFilmes.setAdapter(adapter);

        carregarFilmes(null);

        btnSalvar.setOnClickListener(v -> salvarOuAtualizarFilme());

        listViewFilmes.setOnItemClickListener((parent, view, position, id) -> {
            carregarFilmeParaEdicao(position);
        });

        listViewFilmes.setOnItemLongClickListener((parent, view, position, id) -> {
            exibirDialogoExclusao(position);
            return true;
        });

        spinnerFiltroGenero.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String genero = parent.getItemAtPosition(position).toString();
                carregarFilmes(genero.equals("Todos") ? null : genero);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void carregarFilmes(String generoFiltro) {
        listaFilmesDisplay.clear();
        listaFilmesIds.clear();

        Cursor cursor = dbHelper.getFilmes(generoFiltro);

        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(FilmeDbHelper.COLUMN_ID));
                String titulo = cursor.getString(cursor.getColumnIndexOrThrow(FilmeDbHelper.COLUMN_TITULO));
                int ano = cursor.getInt(cursor.getColumnIndexOrThrow(FilmeDbHelper.COLUMN_ANO));
                int nota = cursor.getInt(cursor.getColumnIndexOrThrow(FilmeDbHelper.COLUMN_NOTA));

                listaFilmesIds.add(id);
                listaFilmesDisplay.add(titulo + " (" + ano + ") - Nota: " + nota);
            } while (cursor.moveToNext());
        }
        cursor.close();
        adapter.notifyDataSetChanged();
    }

    private void salvarOuAtualizarFilme() {
        String titulo = etTitulo.getText().toString();
        String anoStr = etAno.getText().toString();

        if (titulo.isEmpty() || anoStr.isEmpty()) {
            Toast.makeText(this, "Título e Ano são obrigatórios.", Toast.LENGTH_SHORT).show();
            return;
        }

        Filme filme = new Filme();
        filme.setTitulo(titulo);
        filme.setDiretor(etDiretor.getText().toString());
        filme.setAnoLancamento(Integer.parseInt(anoStr));
        filme.setGenero(spinnerGenero.getSelectedItem().toString());
        filme.setNota(Integer.parseInt(spinnerNota.getSelectedItem().toString()));
        filme.setVistoNoCinema(cbVistoCinema.isChecked());

        if (idEmEdicao == -1) {
            dbHelper.adicionarFilme(filme);
            Toast.makeText(this, "Filme salvo!", Toast.LENGTH_SHORT).show();
        } else {
            filme.setId((int) idEmEdicao);
            dbHelper.atualizarFilme(filme);
            Toast.makeText(this, "Filme atualizado!", Toast.LENGTH_SHORT).show();
        }

        limparFormulario();
        carregarFilmes(null);
    }

    private void carregarFilmeParaEdicao(int position) {
        long id = listaFilmesIds.get(position);
        Cursor cursor = dbHelper.getFilmes(null);
        if(cursor.moveToFirst()) {
            do {
                if(cursor.getLong(cursor.getColumnIndexOrThrow(FilmeDbHelper.COLUMN_ID)) == id){
                    etTitulo.setText(cursor.getString(cursor.getColumnIndexOrThrow(FilmeDbHelper.COLUMN_TITULO)));
                    etDiretor.setText(cursor.getString(cursor.getColumnIndexOrThrow(FilmeDbHelper.COLUMN_DIRETOR)));
                    etAno.setText(String.valueOf(cursor.getInt(cursor.getColumnIndexOrThrow(FilmeDbHelper.COLUMN_ANO))));
                    cbVistoCinema.setChecked(cursor.getInt(cursor.getColumnIndexOrThrow(FilmeDbHelper.COLUMN_VISTO_CINEMA)) == 1);

                    setSpinnerSelection(spinnerGenero, cursor.getString(cursor.getColumnIndexOrThrow(FilmeDbHelper.COLUMN_GENERO)));
                    setSpinnerSelection(spinnerNota, String.valueOf(cursor.getInt(cursor.getColumnIndexOrThrow(FilmeDbHelper.COLUMN_NOTA))));

                    btnSalvar.setText("Atualizar");
                    idEmEdicao = id;
                    break;
                }
            } while (cursor.moveToNext());
        }
        cursor.close();
    }

    private void setSpinnerSelection(Spinner spinner, String value) {
        ArrayAdapter adapter = (ArrayAdapter) spinner.getAdapter();
        for (int position = 0; position < adapter.getCount(); position++) {
            if (adapter.getItem(position).equals(value)) {
                spinner.setSelection(position);
                return;
            }
        }
    }


    private void exibirDialogoExclusao(int position) {
        long idParaExcluir = listaFilmesIds.get(position);
        String nomeFilme = listaFilmesDisplay.get(position).split(" \\(")[0];

        new AlertDialog.Builder(this)
                .setTitle("Excluir Filme")
                .setMessage("Tem certeza que deseja excluir o filme '" + nomeFilme + "'?")
                .setPositiveButton("Sim", (dialog, which) -> {
                    dbHelper.deletarFilme(idParaExcluir);
                    Toast.makeText(this, "Filme excluído.", Toast.LENGTH_SHORT).show();
                    limparFormulario();
                    carregarFilmes(null);
                })
                .setNegativeButton("Não", null)
                .show();
    }

    private void limparFormulario() {
        etTitulo.setText("");
        etDiretor.setText("");
        etAno.setText("");
        spinnerGenero.setSelection(0);
        spinnerNota.setSelection(0);
        cbVistoCinema.setChecked(false);
        btnSalvar.setText("Salvar Filme");
        idEmEdicao = -1;
        etTitulo.requestFocus();
    }
}