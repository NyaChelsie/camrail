import { HttpClient } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Reseau } from './reseau';
import { Materiel } from './materiel';
import { Planning } from './planning';

interface Profil { nom: string; email: string; role: string; }

@Component({
  selector: 'app-root',
  imports: [FormsModule, Reseau, Materiel, Planning],
  templateUrl: './app.html',
  styleUrl: './app.scss',
})
export class App {
  private http = inject(HttpClient);
  profil = signal<Profil | null>(null);   // utilisateur connecte
  page = signal('accueil');               // page affichee
  message = signal('');
  inscription = signal(false);
  nom = '';
  email = '';
  motDePasse = '';

  constructor() { this.charger(); }

  // Qui est connecte ?
  charger() {
    this.http.get<Profil>('/api/auth/moi').subscribe({
      next: (p) => this.profil.set(p),
      error: () => this.profil.set(null),
    });
  }

  // Inscription ou connexion
  valider() {
    this.message.set('');
    const corps = { nom: this.nom, email: this.email, motDePasse: this.motDePasse };
    if (this.inscription()) {
      this.http.post('/api/auth/inscription', corps).subscribe({
        next: () => { this.inscription.set(false); this.message.set('Compte cr\u00e9\u00e9, connectez-vous.'); },
        error: () => this.message.set('Refus\u00e9 : e-mail d\u00e9j\u00e0 pris ou mot de passe trop court.'),
      });
    } else {
      this.http.post<Profil>('/api/auth/connexion', corps).subscribe({
        next: (p) => { this.profil.set(p); this.motDePasse = ''; },
        error: () => this.message.set('E-mail ou mot de passe incorrect.'),
      });
    }
  }

  deconnecter() {
    this.http.post('/api/auth/deconnexion', {}).subscribe(() => {
      this.profil.set(null);
      this.page.set('accueil');
      this.charger();
    });
  }
}


