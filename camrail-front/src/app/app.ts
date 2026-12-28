import { HttpClient } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

interface Profil { nom: string; email: string; role: string; }

@Component({
  selector: 'app-root',
  imports: [FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.scss',
})
export class App {
  private http = inject(HttpClient);
  profil = signal<Profil | null>(null);   // utilisateur connecte
  message = signal('');                   // message a afficher
  inscription = signal(false);            // quel formulaire ?
  nom = '';
  email = '';
  motDePasse = '';

  constructor() { this.charger(); }

  // Demande au serveur qui est connecte
  charger() {
    this.http.get<Profil>('/api/auth/moi').subscribe({
      next: (p) => this.profil.set(p),
      error: () => this.profil.set(null),
    });
  }

  valider() {
    this.message.set('');
    const corps = { nom: this.nom, email: this.email, motDePasse: this.motDePasse };
    if (this.inscription()) {
      // Creation de compte
      this.http.post('/api/auth/inscription', corps).subscribe({
        next: () => { this.inscription.set(false); this.message.set('Compte cree, connectez-vous.'); },
        error: () => this.message.set('Refuse : e-mail deja pris ou mot de passe trop court.'),
      });
    } else {
      // Connexion
      this.http.post<Profil>('/api/auth/connexion', corps).subscribe({
        next: (p) => { this.profil.set(p); this.motDePasse = ''; },
        error: () => this.message.set('E-mail ou mot de passe incorrect.'),
      });
    }
  }

  deconnecter() {
    this.http.post('/api/auth/deconnexion', {}).subscribe(() => {
      this.profil.set(null);
      this.charger();   // recupere un nouveau jeton de securite
    });
  }
}
