import { HttpClient } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

interface Gare { id: number; code: string; nom: string; ville: string; croisement: boolean; }
interface Ligne { id: number; nom: string; depart: Gare; arrivee: Gare; }

@Component({
  selector: 'app-reseau',
  imports: [FormsModule],
  template: `
    <h1>Gares et lignes</h1>
    <p class="alerte">{{ message() }}</p>

    <!-- Gares -->
    <div class="bloc">
      <h2>Gares</h2>
      <form (ngSubmit)="ajouterGare()" class="rangee">
        <input name="code" [(ngModel)]="gare.code" placeholder="Code (DLA)" required>
        <input name="nom" [(ngModel)]="gare.nom" placeholder="Nom" required>
        <input name="ville" [(ngModel)]="gare.ville" placeholder="Ville" required>
        <label><input type="checkbox" name="croisement" [(ngModel)]="gare.croisement"> Croisement possible</label>
        <button type="submit">Ajouter</button>
      </form>
      <table>
        <tr><th>Code</th><th>Nom</th><th>Ville</th><th>Croisement</th><th></th></tr>
        @for (g of gares(); track g.id) {
          <tr>
            <td>{{ g.code }}</td><td>{{ g.nom }}</td><td>{{ g.ville }}</td>
            <td>{{ g.croisement ? 'Oui' : 'Non' }}</td>
            <td><button class="danger" (click)="supprimer('gares', g.id)">Supprimer</button></td>
          </tr>
        }
      </table>
    </div>

    <!-- Lignes -->
    <div class="bloc">
      <h2>Lignes</h2>
      <form (ngSubmit)="ajouterLigne()" class="rangee">
        <input name="nomLigne" [(ngModel)]="ligne.nom" placeholder="Nom de la ligne" required>
        <select name="depart" [(ngModel)]="ligne.departId" required>
          <option [ngValue]="null">D&eacute;part</option>
          @for (g of gares(); track g.id) { <option [ngValue]="g.id">{{ g.nom }}</option> }
        </select>
        <select name="arrivee" [(ngModel)]="ligne.arriveeId" required>
          <option [ngValue]="null">Arriv&eacute;e</option>
          @for (g of gares(); track g.id) { <option [ngValue]="g.id">{{ g.nom }}</option> }
        </select>
        <button type="submit">Ajouter</button>
      </form>
      <table>
        <tr><th>Ligne</th><th>D&eacute;part</th><th>Arriv&eacute;e</th><th></th></tr>
        @for (l of lignes(); track l.id) {
          <tr>
            <td>{{ l.nom }}</td><td>{{ l.depart.nom }}</td><td>{{ l.arrivee.nom }}</td>
            <td><button class="danger" (click)="supprimer('lignes', l.id)">Supprimer</button></td>
          </tr>
        }
      </table>
    </div>
  `,
})
export class Reseau {
  private http = inject(HttpClient);
  private url = '/api/circulation';
  gares = signal<Gare[]>([]);
  lignes = signal<Ligne[]>([]);
  message = signal('');
  gare = { code: '', nom: '', ville: '', croisement: false };
  ligne = { nom: '', departId: null as number | null, arriveeId: null as number | null };

  constructor() { this.charger(); }

  // Lire la base
  charger() {
    this.http.get<Gare[]>(`${this.url}/gares`).subscribe((g) => this.gares.set(g));
    this.http.get<Ligne[]>(`${this.url}/lignes`).subscribe((l) => this.lignes.set(l));
  }

  ajouterGare() {
    this.http.post(`${this.url}/gares`, this.gare).subscribe({
      next: () => {
        this.gare = { code: '', nom: '', ville: '', croisement: false };
        this.message.set('');
        this.charger();
      },
      error: () => this.message.set('Gare refus\u00e9e : code d\u00e9j\u00e0 pris ou champ vide.'),
    });
  }

  ajouterLigne() {
    this.http.post(`${this.url}/lignes`, this.ligne).subscribe({
      next: () => {
        this.ligne = { nom: '', departId: null, arriveeId: null };
        this.message.set('');
        this.charger();
      },
      error: () => this.message.set('Ligne refus\u00e9e : nom d\u00e9j\u00e0 pris ou gares identiques.'),
    });
  }

  supprimer(type: 'gares' | 'lignes', id: number) {
    if (!confirm('Supprimer ?')) return;
    this.http.delete(`${this.url}/${type}/${id}`).subscribe({
      next: () => { this.message.set(''); this.charger(); },
      error: () => this.message.set('Suppression impossible : gare utilis\u00e9e par une ligne.'),
    });
  }
}
