import { Injectable } from '@angular/core';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class DocumentMediaService {
  documentUrl(documentId: string): string {
    return `${environment.apiUrl}/documents/${documentId}/content`;
  }
}
