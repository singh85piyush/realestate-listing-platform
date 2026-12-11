export interface Listing {
  id: number;
  title: string;
  description: string;
  cityId: number;
  city: string;
  agentId: number;
  agentName: string;
  askingPrice: number;
  status: 'ACTIVE' | 'SOLD' | 'INACTIVE';
  amenities: string[];
  version: number;
  createdAt: string;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

export interface ListingRequest {
  title: string;
  description: string;
  cityId: number;
  askingPrice: number;
  amenityIds: number[];
}

export interface ListingUpdateRequest {
  version: number;
  listing: ListingRequest;
}

export interface ReferenceOption {
  id: number;
  name: string;
}

export interface ReferenceData {
  cities: ReferenceOption[];
  amenities: ReferenceOption[];
}