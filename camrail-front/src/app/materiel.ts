import { HttpClient } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-materiel',
  imports: [FormsModule],
  template: `
    <h1>Voies et mat&eacute;riel</h1>
    <p class="alerte">{{ message() }}</p>

    <!-- Troncons -->
    <div class="bloc">
      <h2>Tron&ccedil;ons</h2>
      <div class="rangee">
        <select [(ngModel)]="t.ligneId">
          <option [ngValue]="0">Ligne</option>
          @for (l of lignes(); track l.id) { <option [ngValue]="l.id">{{ l.nom }}</option> }
        </select>
        <input type="number" min="1" [(ngModel)]="t.ordre" placeholder="Ordre">
        <input [(ngModel)]="t.nom" placeholder="Nom du tron&ccedil;on">
        <select [(ngModel)]="t.voies">
          <option [ngValue]="1">Voie unique</option><option [ngValue]="2">Double voie</option>
        </select>
        <button (click)="ajouter('troncons?ligneId=' + t.ligneId, t)">Ajouter</button>
      </div>
      <table>
        @for (x of troncons(); track x.id) {
          <tr><td>{{ x.ligne.nom }}</td><td>{{ x.ordre }}. {{ x.nom }}</td><td>{{ x.voies }} voie(s)</td>
          <td><button class="danger" (click)="supprimer('troncons', x.id)">Supprimer</button></td></tr>
        }
      </table>
    </div>

    <!-- Quais -->
    <div class="bloc">
      <h2>Quais</h2>
      <div class="rangee">
        <select [(ngModel)]="q.gareId">
          <option [ngValue]="0">Gare</option>
          @for (g of gares(); track g.id) { <option [ngValue]="g.id">{{ g.nom }}</option> }
        </select>
        <input type="number" min="1" [(ngModel)]="q.numero" placeholder="Num&eacute;ro">
        <button (click)="ajouter('quais?gareId=' + q.gareId, q)">Ajouter</button>
      </div>
      <table>
        @for (x of quais(); track x.id) {
          <tr><td>{{ x.gare.nom }}</td><td>Quai {{ x.numero }}</td>
          <td><button class="danger" (click)="supprimer('quais', x.id)">Supprimer</button></td></tr>
        }
      </table>
    </div>

    <!-- Locomotives -->
    <div class="bloc">
      <h2>Locomotives</h2>
      <div class="rangee">
        <input [(ngModel)]="loco.code" placeholder="Code (LOC-01)">
        <label><input type="checkbox" [(ngModel)]="loco.enPanne"> En panne</label>
        <button (click)="ajouter('locomotives', loco)">Ajouter</button>
      </div>
      <table>
        @for (x of locos(); track x.id) {
          <tr><td>{{ x.code }}</td><td>{{ x.enPanne ? 'En panne' : 'Disponible' }}</td>
          <td><button class="danger" (click)="supprimer('locomotives', x.id)">Supprimer</button></td></tr>
        }
      </table>
    </div>

    <!-- Conducteurs -->
    <div class="bloc">
      <h2>Conducteurs</h2>
      <div class="rangee">
        <input [(ngModel)]="c.nom" placeholder="Nom complet">
        <label><input type="checkbox" [(ngModel)]="c.habilite"> Habilit&eacute;</label>
        <button (click)="ajouter('conducteurs', c)">Ajouter</button>
      </div>
      <table>
        @for (x of conducteurs(); track x.id) {
          <tr><td>{{ x.nom }}</td><td>{{ x.habilite ? 'Habilit\u00e9' : 'Non habilit\u00e9' }}</td>
          <td><button class="danger" (click)="supprimer('conducteurs', x.id)">Supprimer</button></td></tr>
        }
      </table>
    </div>
  `,
})
export class Materiel {
  private http = inject(HttpClient);
  private url = '/api/circulation/';
  lignes = signal<any[]>([]);
  gares = signal<any[]>([]);
  troncons = signal<any[]>([]);
  quais = signal<any[]>([]);
  locos = signal<any[]>([]);
  conducteurs = signal<any[]>([]);
  message = signal('');
  t = { ligneId: 0, ordre: 1, nom: '', voies: 1 };
  q = { gareId: 0, numero: 1 };
  loco = { code: '', enPanne: false };
  c = { nom: '', habilite: true };

  constructor() { this.charger(); }

  // Lire toutes les listes
  charger() {
    const listes = { lignes: this.lignes, gares: this.gares, troncons: this.troncons,
                     quais: this.quais, locomotives: this.locos, conducteurs: this.conducteurs };
    for (const [nom, liste] of Object.entries(listes)) {
      this.http.get<any[]>(this.url + nom).subscribe((d) => liste.set(d));
    }
  }

  ajouter(route: string, corps: object) {
    this.http.post(this.url + route, corps).subscribe({
      next: () => { this.message.set(''); this.charger(); },
      error: () => this.message.set('Refus\u00e9 : champ manquant ou doublon.'),
    });
  }

  supprimer(type: string, id: number) {
    if (!confirm('Supprimer ?')) return;
    this.http.delete(this.url + type + '/' + id).subscribe({
      next: () => { this.message.set(''); this.charger(); },
      error: () => this.message.set('Suppression impossible : \u00e9l\u00e9ment utilis\u00e9.'),
    });
  }
}
