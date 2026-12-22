# TP 10 — Gérer des comptes depuis Android

Dans Android Studio, ouvrir le projet avec le SDK 36. Lancer l’API du TP 8 sur le port 8082 avant l’émulateur. Depuis Android, Retrofit rejoint l’API avec l’adresse `10.0.2.2:8082`. Les sources de l’API sont dans [le dossier du TP 8](../Dependances/TP08-Spring-RestController/).

## Passer de la liste aux opérations sur un compte

L’option JSON ou XML change le format lu par Retrofit. Dans la démonstration, le compte de 4 400 ajouté avec **+** est visible dans la liste en mode XML.

![Le compte ajouté apparaît dans la liste en mode XML](captures/01-liste-xml.png)

Dans la fiche du compte, **Modifier** enregistre le nouveau solde. La liste se met à jour et la lecture de l’API confirme 4 510,25.

![Le nouveau montant est visible après enregistrement](captures/02-compte-modifie.png)

En confirmant la suppression, le compte est retiré de la liste. Une requête sur le même identifiant renvoie ensuite HTTP 404.

![La liste se recharge après la suppression](captures/03-suppression.png)

## Contrôler le formulaire

Un clic sur **Ajouter** avec un solde vide affiche l’erreur de saisie et garde la boîte de dialogue ouverte.

![Champ du solde signalé dans le formulaire](captures/04-validation.png)

[Énoncé du TP 10](https://mliaedu.toubkalit.com/student/courses/7/labs/164)
