// Copy buttons: <button data-copy="element-id" data-done="Copied" hidden>. Progressive
// enhancement only: without JavaScript the button stays hidden and the text can be selected.
document.querySelectorAll("button[data-copy]").forEach((button) => {
  const source = document.getElementById(button.dataset.copy);
  if (!source || !navigator.clipboard) {
    return;
  }
  const label = button.textContent;
  button.hidden = false;
  button.addEventListener("click", async () => {
    await navigator.clipboard.writeText(source.textContent.trim());
    button.textContent = button.dataset.done || label;
    setTimeout(() => (button.textContent = label), 2000);
  });
});
