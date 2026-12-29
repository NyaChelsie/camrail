import { DatePipe } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-planning',
  imports: [FormsModule, DatePipe],
  template: `
    <h1>Planning des trains</h1>

    <!-- Refus ou succes -->
    @if (conflits().length) {
      <div class="bloc">
        @for (c of conflits(); track $index) { <p class="alerte">{{ c }}</p> }
        <p><strong>{{ proposition() }}</strong></p>
      </div>
    }
    <p><strong>{{ succes() }}</strong></p>

    <div class="bloc">
      <h2>Nouveau train</h2>
      <div class="rangee">
        <input [(ngModel)]="f.numero" placeholder="Num&eacute;ro (T1)">
        <select [(ngModel)]="f.ligneId" (ngModelChange)="preparer()">
          <option [ngValue]="0">Ligne</option>
          @for (l of lignes(); track l.id) { <option [ngValue]="l.id">{{ l.nom }}</option> }
        </select>
        <label><input type="checkbox" [(ngModel)]="f.retour" (ngModelChange)="preparer()"> Sens retour</label>
        <select [(ngModel)]="f.locomotiveId">
          <option [ngValue]="0">Locomotive</option>
          @for (x of locos(); track x.id) { <option [ngValue]="x.id">{{ x.code }}</option> }
        </select>
        <select [(ngModel)]="f.conducteurId">
          <option [ngValue]="0">Conducteur</option>
          @for (x of conducteurs(); track x.id) { <option [ngValue]="x.id">{{ x.nom }}</option> }
        </select>
        <select [(ngModel)]="f.quaiDepartId">
          <option [ngValue]="0">Quai de d&eacute;part</option>
          @for (q of quaisDe(true); track q.id) { <option [ngValue]="q.id">{{ q.gare.nom }} - quai {{ q.numero }}</option> }
        </select>
        <select [(ngModel)]="f.quaiArriveeId">
          <option [ngValue]="0">Quai d'arriv&eacute;e</option>
          @for (q of quaisDe(false); track q.id) { <option [ngValue]="q.id">{{ q.gare.nom }} - quai {{ q.numero }}</option> }
        </select>
      </div>

      <!-- Heures de chaque troncon -->
      @for (p of passages; track p.tronconId) {
        <div class="rangee">
          <strong>{{ p.nom }}</strong>
          <label>Entr&eacute;e <input type="datetime-local" [(ngModel)]="p.entree"></label>
          <label>Sortie <input type="datetime-local" [(ngModel)]="p.sortie"></label>
        </div>
      }
      <p><button (click)="planifier()">Planifier</button></p>
    </div>

    <div class="bloc">
      <h2>Trains planifi&eacute;s</h2>
      <table>
        <tr><th>Train</th><th>Ligne</th><th>D&eacute;part</th><th>Arriv&eacute;e</th><th>Loco</th><th>Conducteur</th><th></th></tr>
        @for (x of trajets(); track x.id) {
          <tr>
            <td>{{ x.numero }}</td><td>{{ x.ligne.nom }} {{ x.retour ? '(retour)' : '' }}</td>
            <td>{{ x.passages[0].entree | date:'dd/MM HH:mm' }}</td>
            <td>{{ x.passages[x.passages.length - 1].sortie | date:'dd/MM HH:mm' }}</td>
            <td>{{ x.locomotive.code }}</td><td>{{ x.conducteur.nom }}</td>
            <td><button class="danger" (click)="supprimer(x.id)">Supprimer</button></td>
          </tr>
        }
      </table>
    </div>
  `,
})
export class Planning {
  private http = inject(HttpClient);
  private url = '/api/circulation/';
  lignes = signal<any[]>([]);
  troncons = signal<any[]>([]);
  locos = signal<any[]>([]);
  conducteurs = signal<any[]>([]);
  quais = signal<any[]>([]);
  trajets = signal<any[]>([]);
  conflits = signal<string[]>([]);
  proposition = signal('');
  succes = signal('');
  f = { numero: '', ligneId: 0, retour: false, locomotiveId: 0, conducteurId: 0,
        quaiDepartId: 0, quaiArriveeId: 0 };
  passages: { tronconId: number; nom: string; entree: string; sortie: string }[] = [];

  constructor() { this.charger(); }

  charger() {
    const listes = { lignes: this.lignes, troncons: this.troncons, locomotives: this.locos,
                     conducteurs: this.conducteurs, quais: this.quais, trajets: this.trajets };
    for (const [nom, liste] of Object.entries(listes)) {
      this.http.get<any[]>(this.url + nom).subscribe((d) => liste.set(d));
    }
  }

  // Troncons de la ligne, dans le sens du voyage
  preparer() {
    this.f.quaiDepartId = 0;
    this.f.quaiArriveeId = 0;
    this.passages = this.troncons()
      .filter((t) => t.ligne.id === this.f.ligneId)
      .sort((a, b) => (this.f.retour ? b.ordre - a.ordre : a.ordre - b.ordre))
      .map((t) => ({ tronconId: t.id, nom: t.nom, entree: '', sortie: '' }));
  }

  // Quais de la gare de depart (true) ou d'arrivee (false)
  quaisDe(depart: boolean) {
    const ligne = this.lignes().find((l) => l.id === this.f.ligneId);
    if (!ligne) return [];
    const gare = depart !== this.f.retour ? ligne.depart : ligne.arrivee;
    return this.quais().filter((q) => q.gare.id === gare.id);
  }

  planifier() {
    this.conflits.set([]);
    this.succes.set('');
    this.http.post<any>(this.url + 'trajets', { ...this.f, passages: this.passages }).subscribe({
      next: (r) => { this.succes.set(r.message); this.charger(); },
      error: (e) => {
        this.conflits.set(e.error?.conflits ?? ['Refus\u00e9 : remplissez tous les champs.']);
        this.proposition.set(e.error?.proposition ?? '');
      },
    });
  }

  supprimer(id: number) {
    if (!confirm('Supprimer ce train ?')) return;
    this.http.delete(this.url + 'trajets/' + id).subscribe(() => this.charger());
  }
}
