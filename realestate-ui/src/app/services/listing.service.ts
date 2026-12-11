import { Injectable, inject } from '@angular/core';

import {
  HttpClient,
  HttpParams
} from '@angular/common/http';

import {
  Listing,
  PageResponse,
  ListingRequest,
  ListingUpdateRequest,
  ReferenceData
} from '../models/listing';

@Injectable({
  providedIn: 'root'
})
export class ListingService {

  private http = inject(HttpClient);
  private apiUrl = '/api/listings';

  getListings(
    page = 0,
    size = 10,
    city = '',
    minPrice: number | null = null,
    maxPrice: number | null = null,
    status = '',
    amenityId: number | null = null
  ) {

    let params = new HttpParams()
      .set('page', page)
      .set('size', size);

    if (city.trim()) {
      params = params.set('city', city.trim());
    }

    if (minPrice !== null) {
      params = params.set('minPrice', minPrice);
    }

    if (maxPrice !== null) {
      params = params.set('maxPrice', maxPrice);
    }

    if (status) {
      params = params.set('status', status);
    }

    if (amenityId !== null) {
      params = params.set('amenityId', amenityId);
    }

    return this.http.get<PageResponse<Listing>>(
      this.apiUrl,
      { params }
    );
  }

  getListingById(id: number) {
    return this.http.get<Listing>(
      `${this.apiUrl}/${id}`
    );
  }

  createListing(request: ListingRequest) {
    return this.http.post<Listing>(
      this.apiUrl,
      request
    );
  }

  updateListing(
    id: number,
    request: ListingUpdateRequest
  ) {
    return this.http.put<Listing>(
      `${this.apiUrl}/${id}`,
      request
    );
  }

  getReferenceData() {
    return this.http.get<ReferenceData>(
      '/api/reference'
    );
  }
}