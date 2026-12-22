package ma.projet.restclient;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import ma.projet.restclient.adapter.CompteAdapter;
import ma.projet.restclient.entities.Compte;
import ma.projet.restclient.repository.CompteRepository;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity implements CompteAdapter.OnDeleteClickListener, CompteAdapter.OnUpdateClickListener {
    private RecyclerView recyclerView;
    private CompteAdapter adapter;
    private RadioGroup formatGroup;
    private FloatingActionButton addbtn;
    private int loadSequence;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupRecyclerView();
        setupFormatSelection();
        setupAddButton();

        loadData("JSON");
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        formatGroup = findViewById(R.id.formatGroup);
        addbtn = findViewById(R.id.fabAdd);
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CompteAdapter(this, this);
        recyclerView.setAdapter(adapter);
    }

    private void setupFormatSelection() {
        formatGroup.setOnCheckedChangeListener((group, checkedId) -> loadData(getSelectedFormat()));
    }

    private String getSelectedFormat() {
        return formatGroup.getCheckedRadioButtonId() == R.id.radioXml ? "XML" : "JSON";
    }

    private void setupAddButton() {
        addbtn.setOnClickListener(v -> showAddCompteDialog());
    }

    private void showAddCompteDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_compte, null);

        EditText etSolde = dialogView.findViewById(R.id.etSolde);
        RadioGroup typeGroup = dialogView.findViewById(R.id.typeGroup);

        builder.setView(dialogView)
            .setTitle("Ajouter un compte")
            .setPositiveButton("Ajouter", null)
            .setNegativeButton("Annuler", null);

        AlertDialog dialog = builder.create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            Double solde = readSolde(etSolde);
            if (solde == null) {
                return;
            }

            String type = typeGroup.getCheckedRadioButtonId() == R.id.radioCourant
                ? "COURANT" : "EPARGNE";
            Compte compte = new Compte(null, solde, type, getCurrentDateFormatted());
            addCompte(compte);
            dialog.dismiss();
        });
    }

    private Double readSolde(EditText etSolde) {
        try {
            double solde = Double.parseDouble(etSolde.getText().toString().trim().replace(',', '.'));
            if (Double.isFinite(solde)) {
                return solde;
            }
        } catch (NumberFormatException ignored) {
            // Le champ indique l'erreur de saisie ci-dessous.
        }
        etSolde.setError("Saisissez un solde valide");
        return null;
    }

    private String getCurrentDateFormatted() {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        return formatter.format(calendar.getTime());
    }

    private void addCompte(Compte compte) {
        CompteRepository compteRepository = new CompteRepository("JSON");
        compteRepository.addCompte(compte, new Callback<Compte>() {
            @Override
            public void onResponse(Call<Compte> call, Response<Compte> response) {
                if (response.isSuccessful()) {
                    showToast("Compte ajouté");
                    loadData(getSelectedFormat());
                } else {
                    showToast("Erreur lors de l'ajout");
                }
            }

            @Override
            public void onFailure(Call<Compte> call, Throwable t) {
                showToast("Erreur lors de l'ajout");
            }
        });
    }

    private void loadData(String format) {
        int sequence = ++loadSequence;
        CompteRepository compteRepository = new CompteRepository(format);
        compteRepository.getAllCompte(new Callback<List<Compte>>() {
            @Override
            public void onResponse(Call<List<Compte>> call, Response<List<Compte>> response) {
                if (sequence != loadSequence) {
                    return;
                }
                if (response.isSuccessful() && response.body() != null) {
                    List<Compte> comptes = response.body();
                    runOnUiThread(() -> adapter.updateData(comptes));
                } else {
                    showToast("Erreur: HTTP " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<Compte>> call, Throwable t) {
                if (sequence == loadSequence) {
                    Log.w("RestClient", "Impossible de charger les comptes au format " + format, t);
                    showToast("Impossible de charger les comptes au format " + format);
                }
            }
        });
    }

    @Override
    public void onUpdateClick(Compte compte) {
        showUpdateCompteDialog(compte);
    }

    private void showUpdateCompteDialog(Compte compte) {
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_compte, null);

        EditText etSolde = dialogView.findViewById(R.id.etSolde);
        RadioGroup typeGroup = dialogView.findViewById(R.id.typeGroup);
        etSolde.setText(String.valueOf(compte.getSolde()));
        if ("COURANT".equalsIgnoreCase(compte.getType())) {
            typeGroup.check(R.id.radioCourant);
        } else if ("EPARGNE".equalsIgnoreCase(compte.getType())) {
            typeGroup.check(R.id.radioEpargne);
        }

        builder.setView(dialogView)
            .setTitle("Modifier un compte")
            .setPositiveButton("Modifier", null)
            .setNegativeButton("Annuler", null);

        AlertDialog dialog = builder.create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            Double solde = readSolde(etSolde);
            if (solde == null) {
                return;
            }

            String type = typeGroup.getCheckedRadioButtonId() == R.id.radioCourant
                ? "COURANT" : "EPARGNE";
            updateCompte(new Compte(compte.getId(), solde, type, compte.getDateCreation()));
            dialog.dismiss();
        });
    }

    private void updateCompte(Compte compte) {
        CompteRepository compteRepository = new CompteRepository("JSON");
        compteRepository.updateCompte(compte.getId(), compte, new Callback<Compte>() {
            @Override
            public void onResponse(Call<Compte> call, Response<Compte> response) {
                if (response.isSuccessful()) {
                    showToast("Compte modifié");
                    loadData(getSelectedFormat());
                } else {
                    showToast("Erreur lors de la modification");
                }
            }

            @Override
            public void onFailure(Call<Compte> call, Throwable t) {
                showToast("Erreur lors de la modification");
            }
        });
    }

    @Override
    public void onDeleteClick(Compte compte) {
        showDeleteConfirmationDialog(compte);
    }

    private void showDeleteConfirmationDialog(Compte compte) {
        new AlertDialog.Builder(this)
            .setTitle("Confirmation")
            .setMessage("Voulez-vous vraiment supprimer ce compte ?")
            .setPositiveButton("Oui", (dialog, which) -> deleteCompte(compte))
            .setNegativeButton("Non", null)
            .show();
    }

    private void deleteCompte(Compte compte) {
        CompteRepository compteRepository = new CompteRepository("JSON");
        compteRepository.deleteCompte(compte.getId(), new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    showToast("Compte supprimé");
                    loadData(getSelectedFormat());
                } else {
                    showToast("Erreur lors de la suppression");
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                showToast("Erreur lors de la suppression");
            }
        });
    }

    private void showToast(String message) {
        runOnUiThread(() -> Toast.makeText(MainActivity.this, message, Toast.LENGTH_LONG).show());
    }
}
