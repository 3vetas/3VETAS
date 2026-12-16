// Todas las respuestas de la API de Jabi vienen envueltas así (ApiResponse y ApiMetadata).
export interface ApiMetadata {
  timestamp: string;
  status: number;
  path: string;
}

export interface ApiResponse<T> {
  metadata: ApiMetadata;
  message: string;
  data: T;
}
