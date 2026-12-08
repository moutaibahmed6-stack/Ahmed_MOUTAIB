import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { catchError, forkJoin, map, of } from 'rxjs';

interface Customer {
  id: number;
  name: string;
  email: string;
}

interface Product {
  id: number;
  name: string;
  price: number;
  quantity: number;
}

interface BillItem {
  product?: Product;
  quantity: number;
  unitPrice?: number;
  amount?: number;
}

interface Bill {
  id: number;
  billingDate?: string;
  customer?: Customer;
  customerId?: number;
  items?: BillItem[];
  total?: number;
}

type Page = 'dashboard' | 'clients' | 'produits' | 'factures';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App implements OnInit {
  private readonly http = inject(HttpClient);

  readonly page = signal<Page>('dashboard');
  readonly clients = signal<Customer[]>([]);
  readonly produits = signal<Product[]>([]);
  readonly factures = signal<Bill[]>([]);
  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly error = signal('');
  readonly warning = signal('');
  readonly success = signal('');
  readonly showForm = signal(false);
  readonly selectedBill = signal<Bill | null>(null);

  readonly valeurStock = computed(() =>
    this.produits().reduce((total, p) => total + p.price * p.quantity, 0)
  );
  readonly montantFactures = computed(() =>
    this.factures().reduce((total, bill) => total + (bill.total ?? 0), 0)
  );

  draft = { customerId: 0, productId: 0, quantity: 1 };

  ngOnInit(): void {
    this.actualiser();
  }

  aller(page: Page): void {
    this.page.set(page);
    this.error.set('');
    this.success.set('');
    this.selectedBill.set(null);
  }

  titre(): string {
    const titres: Record<Page, string> = {
      dashboard: 'Vue d’ensemble',
      clients: 'Gestion des clients',
      produits: 'Gestion des produits',
      factures: 'Gestion des factures',
    };
    return titres[this.page()];
  }

  actualiser(): void {
    this.loading.set(true);
    this.error.set('');
    this.warning.set('');

    const problemes: string[] = [];

    forkJoin({
      clients: this.http.get<Customer[]>('/customer-service/customers').pipe(
        catchError(() => {
          problemes.push('Clients (8081)');
          return of([] as Customer[]);
        })
      ),
      produits: this.http.get<Product[]>('/inventory-service/products').pipe(
        catchError(() => {
          problemes.push('Produits (8082)');
          return of([] as Product[]);
        })
      ),
      factures: this.http.get<Bill[]>('/billing-service/bills').pipe(
        map((reponse) => Array.isArray(reponse) ? reponse : []),
        catchError(() =>
          // Certains exercices exposent /bills/1 mais pas la liste /bills.
          this.http.get<Bill>('/billing-service/bills/1').pipe(
            map((facture) => [facture]),
            catchError(() => {
              problemes.push('Factures (8083)');
              return of([] as Bill[]);
            })
          )
        )
      ),
    }).subscribe({
      next: ({ clients, produits, factures }) => {
        this.clients.set(clients);
        this.produits.set(produits);
        this.factures.set(factures);
        if (problemes.length) {
          this.warning.set('Certains services ne répondent pas : ' + problemes.join(', ') + '. Vérifie Eureka et la Gateway, puis clique sur Actualiser.');
        }
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
        this.error.set('La Gateway ne répond pas. Vérifie que le service du port 8888 est démarré.');
      },
    });
  }

  ouvrirCreation(): void {
    this.page.set('factures');
    this.selectedBill.set(null);
    this.error.set('');
    this.success.set('');
    this.draft = {
      customerId: this.clients()[0]?.id ?? 0,
      productId: this.produits()[0]?.id ?? 0,
      quantity: 1,
    };
    this.showForm.set(true);
  }

  creerFacture(): void {
    const customerId = Number(this.draft.customerId);
    const productId = Number(this.draft.productId);
    const quantity = Number(this.draft.quantity);

    if (!customerId || !productId || !Number.isInteger(quantity) || quantity < 1) {
      this.error.set('Choisis un client, un produit et une quantité entière supérieure à zéro.');
      return;
    }

    const produit = this.produits().find((p) => p.id === productId);
    if (produit && quantity > produit.quantity) {
      this.error.set('La quantité demandée dépasse le stock disponible.');
      return;
    }

    this.saving.set(true);
    this.error.set('');

    this.http.post<Bill>('/billing-service/bills', {
      customerId,
      items: [{ productId, quantity }],
    }).subscribe({
      next: (facture) => {
        this.saving.set(false);
        this.showForm.set(false);
        if (facture?.id) {
          this.factures.update((actuelles) => [facture, ...actuelles.filter((f) => f.id !== facture.id)]);
          this.selectedBill.set(facture);
        }
        this.success.set('Facture créée avec succès !');
      },
      error: (err) => {
        this.saving.set(false);
        this.error.set('Création impossible (HTTP ' + (err?.status || 'réseau') + '). Vérifie que Billing Service est démarré et que le client / produit existe.');
      },
    });
  }

  voirFacture(bill: Bill): void {
    this.page.set('factures');
    this.showForm.set(false);
    this.selectedBill.set(bill);
  }

  nomClient(bill: Bill): string {
    return bill.customer?.name ?? this.clients().find((c) => c.id === bill.customerId)?.name ?? 'Client non renseigné';
  }

  referenceProduit(item: BillItem): string {
    return item.product?.name ?? 'Produit';
  }

  montantLigne(item: BillItem): number {
    return item.amount ?? (item.unitPrice ?? item.product?.price ?? 0) * item.quantity;
  }
}
