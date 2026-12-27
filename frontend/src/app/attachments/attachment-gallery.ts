import { Component, HostListener, input, OnDestroy, signal, computed, inject, effect } from '@angular/core';
import { DomSanitizer, SafeResourceUrl } from '@angular/platform-browser';
import { CommonModule } from '@angular/common';
import { AttachmentService } from '@services/attachment';

export interface GalleryFile {
  id: number;
  fileName: string;
}

const IMAGE_EXTENSIONS = ['jpg', 'jpeg', 'png', 'gif', 'webp'];

@Component({
  selector: 'app-attachment-gallery',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './attachment-gallery.html'
})
export class AttachmentGallery implements OnDestroy {
  private attachmentService = inject(AttachmentService);
  private sanitizer = inject(DomSanitizer);

  attachments = input.required<GalleryFile[]>();
  imageUrls = signal<Record<number, string>>({});

  showGallery = signal(false);
  currentIndex = signal(0);
  open(index = 0) { this.currentIndex.set(index); this.showGallery.set(true); }
  close() { this.showGallery.set(false); }
  prev() { this.currentIndex.update(i => (i - 1 + this.images().length) % this.images().length); }
  next() { this.currentIndex.update(i => (i + 1) % this.images().length); }

  images = computed(() =>
    this.attachments().filter(f =>
      IMAGE_EXTENSIONS.some(ext => f.fileName.toLowerCase().endsWith(`.${ext}`))
    )
  );

  documents = computed(() =>
    this.attachments().filter(f =>
      !IMAGE_EXTENSIONS.some(ext => f.fileName.toLowerCase().endsWith(`.${ext}`))
    )
  );

  constructor() {
    // Ładowanie URL-i dla obrazków (aby móc je wyświetlić)
    effect(() => {
      this.images().forEach(img => {
        if (!this.imageUrls()[img.id]) {
          this.attachmentService.getImageUrl(img.id).subscribe(url => {
            this.imageUrls.update(urls => ({ ...urls, [img.id]: url }));
          });
        }
      });
    });
  }

  resolveUrl(id: number) { return this.imageUrls()[id] || ''; }

  // podgląd pdf
  previewFile = signal<GalleryFile | null>(null);
  previewUrl = signal<SafeResourceUrl | null>(null);
  errorMessage = signal<string | null>(null);
  private previewBlobUrl: string | null = null;

  isPdf(file: GalleryFile) { return file.fileName.toLowerCase().endsWith('.pdf'); }

  openPreview(file: GalleryFile) {
    this.errorMessage.set(null);
    this.attachmentService.downloadFile(file.id).subscribe({
      next: (blob) => {
        // typ na sztywno, żeby przeglądarka potraktowała plik tylko jako pdf
        this.previewBlobUrl = URL.createObjectURL(new Blob([blob], { type: 'application/pdf' }));
        this.previewUrl.set(this.sanitizer.bypassSecurityTrustResourceUrl(this.previewBlobUrl));
        this.previewFile.set(file);
      },
      error: (err) => this.showError(err.error)
    });
  }

  closePreview() {
    if (this.previewBlobUrl) URL.revokeObjectURL(this.previewBlobUrl);
    this.previewBlobUrl = null;
    this.previewUrl.set(null);
    this.previewFile.set(null);
  }

  @HostListener('document:keydown.escape')
  onEscape() {
    this.closePreview();
    this.close();
  }

  download(id: number, fileName: string) {
    this.errorMessage.set(null);
    this.attachmentService.downloadFile(id).subscribe({
      next: (blob) => this.attachmentService.saveBlobToDisk(blob, fileName),
      error: (err) => this.showError(err.error)
    });
  }

  ngOnDestroy() {
    this.closePreview();
  }

  // przy pobieraniu pliku nawet błąd z backendu przychodzi jako blob
  private async showError(error: Blob) {
    this.errorMessage.set(JSON.parse(await error.text()).message);
  }
}
