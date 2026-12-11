import {
  Component,
  inject,
  OnInit,
  signal
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { ListingService } from './services/listing.service';
import { AuthService } from './services/auth.service';
import { OfferService } from './services/offer.service';

import {
  Listing,
  ListingRequest,
  ReferenceOption
} from './models/listing';
import { Offer } from './models/offer';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App implements OnInit {

  private listingService = inject(ListingService);
  private offerService = inject(OfferService);

  auth = inject(AuthService);

  listings = signal<Listing[]>([]);
  loading = signal(true);
  error = signal('');

  // Authentication
  showLogin = signal(false);
  loginError = signal('');
  loggingIn = signal(false);

  email = '';
  password = '';

  // Filters
  city = '';
  minPrice: number | null = null;
  maxPrice: number | null = null;
  status = '';

  page = signal(0);
  size = 10;
  totalPages = signal(0);
  totalElements = signal(0);
  filterError = signal('');

  // Offers
  showOffers = signal(false);
  offers = signal<Offer[]>([]);
  offersLoading = signal(false);

  selectedListing = signal<Listing | null>(null);
  offerAmount: number | null = null;

  offerError = signal('');
  offerMessage = signal('');
  offerBusy = signal(false);

  // Reference data
cities = signal<ReferenceOption[]>([]);
amenities = signal<ReferenceOption[]>([]);
referenceError = signal('');

amenityFilter: number | null = null;

// Agent property management
showPropertyForm = signal(false);

editingListing = signal<Listing | null>(null);

propertyTitle = '';
propertyDescription = '';
propertyCityId: number | null = null;
propertyPrice: number | null = null;
propertyAmenityIds: number[] = [];

propertyError = signal('');
propertyMessage = signal('');
propertyBusy = signal(false);

  ngOnInit(): void {
  this.loadListings();
  this.loadReferenceData();
}

  loadListings(): void {

    this.loading.set(true);
    this.error.set('');

   this.listingService.getListings(
  this.page(),
  this.size,
  this.city,
  this.minPrice,
  this.maxPrice,
  this.status,
  this.amenityFilter
).subscribe({

      next: response => {
        this.listings.set(response.content);
        this.totalPages.set(response.totalPages);
        this.totalElements.set(response.totalElements);
        this.loading.set(false);
      },

      error: () => {
        this.listings.set([]);
        this.error.set('Unable to load properties.');
        this.loading.set(false);
      }
    });
  }

  applyFilters(): void {

    this.filterError.set('');

    if (
      (this.minPrice !== null && this.minPrice < 0) ||
      (this.maxPrice !== null && this.maxPrice < 0)
    ) {
      this.filterError.set('Prices cannot be negative.');
      return;
    }

    if (
      this.minPrice !== null &&
      this.maxPrice !== null &&
      this.minPrice > this.maxPrice
    ) {
      this.filterError.set(
        'Minimum price cannot exceed maximum price.'
      );
      return;
    }

    this.page.set(0);
    this.loadListings();
  }

  resetFilters(): void {
    this.city = '';
    this.minPrice = null;
    this.maxPrice = null;
    this.status = '';

    this.filterError.set('');
    this.page.set(0);
    this.loadListings();
    this.amenityFilter = null;
  }

  nextPage(): void {
    if (this.page() + 1 < this.totalPages()) {
      this.page.update(value => value + 1);
      this.loadListings();
    }
  }

  previousPage(): void {
    if (this.page() > 0) {
      this.page.update(value => value - 1);
      this.loadListings();
    }
  }

  login(): void {

    this.loginError.set('');

    if (!this.email.trim() || !this.password) {
      this.loginError.set('Please enter email and password.');
      return;
    }

    this.loggingIn.set(true);

    this.auth.login({
      email: this.email.trim(),
      password: this.password
    }).subscribe({

      next: () => {
        this.showLogin.set(false);
        this.loggingIn.set(false);
        this.password = '';
      },

      error: err => {
        this.loginError.set(
          err.status === 401
            ? 'Invalid email or password.'
            : 'Unable to log in. Please try again.'
        );

        this.loggingIn.set(false);
      }
    });
  }

  logout(): void {
    this.auth.logout();

    this.email = '';
    this.password = '';

    this.offers.set([]);
    this.selectedListing.set(null);
    this.offerAmount = null;

    this.offerError.set('');
    this.offerMessage.set('');

    this.showOffers.set(false);
    this.showLogin.set(false);
  }

  goToProperties(): void {
    this.showLogin.set(false);
    this.showOffers.set(false);

    this.selectedListing.set(null);
    this.offerError.set('');
    this.offerMessage.set('');

    this.loadListings();
  }

  // Buyer: Select a property
  openOfferForm(listing: Listing): void {

    if (!this.auth.isBuyer() || listing.status !== 'ACTIVE') {
      return;
    }

    this.selectedListing.set(listing);
    this.offerAmount = listing.askingPrice;

    this.offerError.set('');
    this.offerMessage.set('');
  }

  cancelOffer(): void {
    this.selectedListing.set(null);
    this.offerAmount = null;
    this.offerError.set('');
  }

  // Buyer: Submit an offer
  submitOffer(): void {

    if (this.offerBusy() || !this.auth.isBuyer()) {
      return;
    }

    const listing = this.selectedListing();
    const amount = this.offerAmount;

    this.offerError.set('');
    this.offerMessage.set('');

    if (!listing || amount === null || amount <= 0) {
      this.offerError.set('Enter a valid offer amount.');
      return;
    }

    this.offerBusy.set(true);

    this.offerService.createOffer({
      listingId: listing.id,
      offerAmount: amount
    }).subscribe({

      next: () => {
        this.cancelOffer();
        this.offerMessage.set('Offer submitted successfully!');
        this.offerBusy.set(false);
      },

      error: err => {
        this.offerError.set(
          err.error?.message ||
          'Unable to submit offer. Please try again.'
        );

        this.offerBusy.set(false);
      }
    });
  }

  // Buyer and Agent: View offers
  openOffers(): void {

    if (!this.auth.isLoggedIn()) {
      return;
    }

    this.showLogin.set(false);
    this.showOffers.set(true);

    this.selectedListing.set(null);
    this.offerError.set('');
    this.offerMessage.set('');

    this.loadOffers();
  }

  loadOffers(): void {

    this.offersLoading.set(true);
    this.offerError.set('');

    this.offerService.getMyOffers().subscribe({

      next: response => {
        this.offers.set(response);
        this.offersLoading.set(false);
      },

      error: err => {
        this.offers.set([]);

        this.offerError.set(
          err.status === 401
            ? 'Session expired. Please log in again.'
            : 'Unable to load offers.'
        );

        this.offersLoading.set(false);
      }
    });
  }

  // Agent: Accept or reject an offer
  updateOffer(
    offer: Offer,
    action: 'accept' | 'reject'
  ): void {

    if (
      !this.auth.isAgent() ||
      this.offerBusy() ||
      offer.status !== 'PENDING'
    ) {
      return;
    }

    if (!window.confirm(`Are you sure you want to ${action} this offer?`)) {
      return;
    }

    this.offerBusy.set(true);
    this.offerError.set('');
    this.offerMessage.set('');

    const request = action === 'accept'
      ? this.offerService.acceptOffer(
          offer.listingId,
          offer.id
        )
      : this.offerService.rejectOffer(
          offer.listingId,
          offer.id
        );

    request.subscribe({

      next: () => {
        this.offerMessage.set(
          action === 'accept'
            ? 'Offer accepted successfully.'
            : 'Offer rejected successfully.'
        );

        this.offerBusy.set(false);

        this.loadOffers();
        this.loadListings();
      },

      error: err => {
        this.offerError.set(
          err.error?.message ||
          'Unable to update offer. Please try again.'
        );

        this.offerBusy.set(false);
      }
    });
  }
  loadReferenceData(): void {

  this.referenceError.set('');

  this.listingService.getReferenceData().subscribe({

    next: response => {
      this.cities.set(response.cities);
      this.amenities.set(response.amenities);
    },

    error: () => {
      this.referenceError.set(
        'Unable to load cities and amenities.'
      );
    }
  });
}

openCreateProperty(): void {

  if (!this.auth.isAgent()) {
    return;
  }

  this.goToProperties();

  this.editingListing.set(null);

  this.propertyTitle = '';
  this.propertyDescription = '';
  this.propertyCityId = null;
  this.propertyPrice = null;
  this.propertyAmenityIds = [];

  this.propertyError.set('');
  this.propertyMessage.set('');

  this.showPropertyForm.set(true);
}

openEditProperty(listing: Listing): void {

  if (
    !this.auth.isAgent() ||
    listing.agentId !== this.auth.user()?.userId ||
    listing.status === 'SOLD'
  ) {
    return;
  }

  this.editingListing.set(listing);

  this.propertyTitle = listing.title;
  this.propertyDescription = listing.description;
  this.propertyCityId = listing.cityId;
  this.propertyPrice = listing.askingPrice;

  this.propertyAmenityIds = this.amenities()
    .filter(amenity =>
      listing.amenities.includes(amenity.name)
    )
    .map(amenity => amenity.id);

  this.propertyError.set('');
  this.propertyMessage.set('');

  this.showPropertyForm.set(true);
}

toggleAmenity(id: number, checked: boolean): void {

  if (checked) {

    if (!this.propertyAmenityIds.includes(id)) {
      this.propertyAmenityIds = [
        ...this.propertyAmenityIds,
        id
      ];
    }

  } else {

    this.propertyAmenityIds =
      this.propertyAmenityIds.filter(
        amenityId => amenityId !== id
      );
  }
}

closePropertyForm(): void {

  if (this.propertyBusy()) {
    return;
  }

  this.showPropertyForm.set(false);
  this.editingListing.set(null);
  this.propertyError.set('');
}

saveProperty(): void {

  if (!this.auth.isAgent() || this.propertyBusy()) {
    return;
  }

  this.propertyError.set('');

  if (
    !this.propertyTitle.trim() ||
    !this.propertyDescription.trim() ||
    this.propertyCityId === null ||
    this.propertyPrice === null ||
    !Number.isFinite(this.propertyPrice) ||
    this.propertyPrice <= 0
  ) {
    this.propertyError.set(
      'Please enter all required property details.'
    );
    return;
  }

  const request: ListingRequest = {
    title: this.propertyTitle.trim(),
    description: this.propertyDescription.trim(),
    cityId: this.propertyCityId,
    askingPrice: this.propertyPrice,
    amenityIds: this.propertyAmenityIds
  };

  const editing = this.editingListing();

  this.propertyBusy.set(true);

  const operation = editing

    ? this.listingService.updateListing(
        editing.id,
        {
          version: editing.version,
          listing: request
        }
      )

    : this.listingService.createListing(request);

  operation.subscribe({

    next: response => {

      this.propertyBusy.set(false);

      this.closePropertyForm();

      this.propertyMessage.set(
        editing
          ? 'Property updated successfully!'
          : 'Property created successfully! ID: ' + response.id
      );

      if (editing) {
        this.loadListings();
      } else {
        this.resetFilters();
      }
    },

    error: err => {

      if (err.status === 409) {

        this.propertyError.set(
          'This property has changed. Close this form, refresh the property list and try again.'
        );

      } else if (err.status === 403) {

        this.propertyError.set(
          'You are not authorized to modify this property.'
        );

      } else if (err.status === 401) {

        this.propertyError.set(
          'Session expired. Please log in again.'
        );

      } else {

        this.propertyError.set(
          err.error?.message ||
          'Unable to save property.'
        );
      }

      this.propertyBusy.set(false);
    }
  });
}
}