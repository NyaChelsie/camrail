import { DatePipe } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { toDataURL } from 'qrcode';

@Component({
  selector: 'app-voyageur',
  imports: [DatePipe],
  template: `
    <h1>R&eacute;server un billet</h1>
    <p class="alerte">{{ message() }}</p>

    @for (v of voyages(); track v.id) {
      <div class="bloc">
        <h2>{{ v.depart }} &rarr; {{ v.arrivee }}</h2>
        <p>Train {{ v.numero }} - {{ v.heure | date:'dd/MM/yyyy HH:mm' }} - {{ v.prix }} FCFA</p>
        <button (click)="choisir(v.id)">Choisir mon si&egrave;ge ({{ v.places - v.occupes.length }} libres)</button>

        @if (choisi() === v.id) {
          <div class="sieges">
            @for (s of numeros; track s) {
              <button [disabled]="v.occupes.includes(s)" (click)="reserver(v, s)">{{ s }}</button>
            }
          </div>
        }
      </div>
    } @empty {
      <div class="bloc">Aucun train &agrave; venir pour le moment.</div>
    }

    <h2>Mes billets</h2>
    @for (b of billets(); track b.code) {
      <div class="bloc">
        <strong>{{ b.depart }} &rarr; {{ b.arrivee }}</strong>
        <p>Train {{ b.numero }} - si&egrave;ge {{ b.siege }} - {{ b.heure | date:'dd/MM/yyyy HH:mm' }}</p>
        @if (qr()[b.code]; as image) {
          <p><img [src]="image" alt="Code QR du billet" width="180"></p>
          <p><a [href]="image" [download]="'billet-' + b.siege + '.png'">T&eacute;l&eacute;charger le code QR</a></p>
        }
        <small>{{ b.code }}</small>
      </div>
    } @empty {
      <p>Vous n'avez pas encore de billet.</p>
    }
  `,
})
export class Voyageur {
  private http = inject(HttpClient);
  voyages = signal<any[]>([]);
  billets = signal<any[]>([]);
  qr = signal<Record<string, string>>({});
  choisi = signal(0);
  message = signal('');
  numeros = Array.from({ length: 40 }, (_, i) => i + 1);   // sieges 1 a 40

  constructor() { this.charger(); }

  charger() {
    this.http.get<any[]>('/api/voyages').subscribe((d) => this.voyages.set(d));
    this.http.get<any[]>('/api/billets/mes').subscribe((d) => {
      this.billets.set(d);
      for (const b of d) {
        toDataURL(b.code).then((image) => this.qr.update((m) => ({ ...m, [b.code]: image })));
      }
    });
  }

  choisir(id: number) { this.choisi.set(id); }

  reserver(v: any, siege: number) {
    if (!confirm('R\u00e9server le si\u00e8ge ' + siege + ' ?')) return;
    this.http.post('/api/billets', { trajetId: v.id, siege }).subscribe({
      next: () => { this.message.set(''); this.choisi.set(0); this.charger(); },
      error: () => { this.message.set('Ce si\u00e8ge n\'est plus disponible.'); this.charger(); },
    });
  }
}

