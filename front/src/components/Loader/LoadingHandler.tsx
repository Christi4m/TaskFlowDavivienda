import React from "react";
import { useLoading } from "../../hooks";
import { Loader } from "./Loader";

/**
 * Lee el LoadingContext y renderiza el Loader global
 * Equivalente a components/Loader/LoadingHandler.tsx de Flowin
 */
export function LoadingHandler() {
  const { loading } = useLoading();

  if (!loading) return null;

  return <Loader label="Cargando..." />;
}
