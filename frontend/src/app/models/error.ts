// pole formularza -> komunikat z messages.properties
export type FieldErrors = Record<string, string>;

export interface ErrorResponse {
  message: string;
  date: string;
  status: number;
  errors?: FieldErrors | null;
}

export function createErrorResponse(message: string, status: number): ErrorResponse {
  return {
    message, date: new Date().toISOString(), status
  };
}
