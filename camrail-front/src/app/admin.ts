import { DatePipe } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';

@Component({
  selector: 'app-admin',
  imports: [DatePipe],
  template: `
    <h1>Demandes de remboursement</h1>
    <p class="alerte">{{ message() }}</p>

    @for (r of demandes(); track r.id) {
      <div class="bloc">
        <strong>{{ r.trajet }}</strong>
        <p>{{ r.voyageur }}</p>
        <p>Train {{ r.train }} - si&egrave;ge {{ r.siege }} - {{ r.depart | date:'dd/MM/yyyy HH:mm' }} - {{ r.montant }} FCFA</p>
        <p>Statut : <strong>{{ libelles[r.statut] }}</strong></p>
        @if (r.statut === 'EN_ATTENTE') {
          <button (click)="traiter(r.id, 'accepter')">Accepter</button>
          <button (click)="traiter(r.id, 'refuser')">Refuser</button>
        }
      </div>
    } @empty {
      <div class="bloc">Aucune demande pour le moment.</div>
    }
  `,
})
export class Admin {
  private http = inject(HttpClient);
  demandes = signal<any[]>([]);
  message = signal('');
  libelles: Record<string, string> = {
    EN_ATTENTE: 'En attente',
    ACCEPTEE: 'Accept\u00e9e',
    REFUSEE: 'Refus\u00e9e',
  };

  constructor() { this.charger(); }

  charger() {
    this.http.get<any[]>('/api/admin/remboursements').subscribe((d) => this.demandes.set(d));
  }

  traiter(id: number, decision: string) {
    if (!confirm('Confirmer : ' + decision + ' cette demande ?')) return;
    this.http.post('/api/admin/remboursements/' + id + '/' + decision, {}).subscribe({
      next: () => { this.message.set('D\u00e9cision enregistr\u00e9e.'); this.charger(); },
      error: () => { this.message.set('Action impossible.'); this.charger(); },
    });
  }
}
