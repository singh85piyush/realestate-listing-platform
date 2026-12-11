import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Offer, OfferRequest } from '../models/offer';

@Injectable({
  providedIn: 'root'
})
export class OfferService {

  private http = inject(HttpClient);
  private apiUrl = '/api/offers';

  createOffer(request: OfferRequest) {
    return this.http.post<Offer>(
      this.apiUrl,
      request
    );
  }

  getMyOffers() {
    return this.http.get<Offer[]>(
      `${this.apiUrl}/mine`
    );
  }

  acceptOffer(listingId: number, offerId: number) {
    return this.http.patch<Offer>(
      `${this.apiUrl}/${listingId}/${offerId}/accept`,
      null
    );
  }

  rejectOffer(listingId: number, offerId: number) {
    return this.http.patch<Offer>(
      `${this.apiUrl}/${listingId}/${offerId}/reject`,
      null
    );
  }
}