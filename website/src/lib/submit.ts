import { church } from '../content';

/**
 * Sends a form's contents.
 *
 * Today this opens the visitor's email app with the message filled in, addressed to the church.
 * To deliver straight to an inbox instead, replace the body of this function with a POST to a
 * form service (Formspree, Web3Forms, a Supabase edge function, etc.) and keep the same signature.
 */
export async function submitForm(subject: string, fields: Record<string, string>) {
  const body = Object.entries(fields)
    .filter(([, v]) => v.trim())
    .map(([k, v]) => `${k}:\n${v}`)
    .join('\n\n');
  window.location.href = `mailto:${church.email}?subject=${encodeURIComponent(subject)}&body=${encodeURIComponent(body)}`;
}
