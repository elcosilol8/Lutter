package dev.rotalex.lutter.codegen.multitarget.html

import dev.rotalex.lutter.model.multitarget.MtDocument

/**
 * The generated app.js: vanilla JavaScript with no dependencies wiring
 * data-action dispatch, two-way data-bind updates against a host state
 * object, conditional visibility, repeat cloning, native dialog open and
 * close, tab keyboard navigation, slider fill and theme toggling. Hosts
 * provide window.__MT_STATE__ and window.__MT_HANDLERS__ before loading it.
 */
public object HtmlScript {
    /** Script body shared by every generated page. */
    public val scriptBody: String = """"use strict";
const state = window.__MT_STATE__ || {};
const handlers = window.__MT_HANDLERS__ || {};
function resolvePath(path) {
  return path.split(".").reduce(function (acc, key) {
    return acc == null ? undefined : acc[key];
  }, state);
}
function assignPath(path, value) {
  const parts = path.split(".");
  let target = state;
  for (let i = 0; i < parts.length - 1; i++) {
    if (target[parts[i]] == null) target[parts[i]] = {};
    target = target[parts[i]];
  }
  target[parts[parts.length - 1]] = value;
}
function applyBindings(root) {
  root.querySelectorAll("[data-bind]").forEach(function (el) {
    const value = resolvePath(el.getAttribute("data-bind"));
    if (value === undefined) return;
    if (el instanceof HTMLInputElement && el.type === "checkbox") {
      el.checked = Boolean(value);
      el.setAttribute("aria-checked", String(Boolean(value)));
    } else if (el instanceof HTMLInputElement || el instanceof HTMLTextAreaElement) {
      el.value = String(value);
    } else {
      el.textContent = String(value);
    }
  });
}
function applyConditions(root) {
  root.querySelectorAll("[data-condition]").forEach(function (el) {
    const value = resolvePath(el.getAttribute("data-condition"));
    if (value !== undefined) el.hidden = !value;
  });
  root.querySelectorAll("[data-condition-inverse]").forEach(function (el) {
    const value = resolvePath(el.getAttribute("data-condition-inverse"));
    if (value !== undefined) el.hidden = Boolean(value);
  });
}
function expandRepeats(root) {
  root.querySelectorAll("[data-repeat]").forEach(function (host) {
    const items = resolvePath(host.getAttribute("data-repeat"));
    const template = host.querySelector("template[data-repeat-template]");
    if (!Array.isArray(items) || !template) return;
    host.querySelectorAll("[data-repeat-clone]").forEach(function (node) { node.remove(); });
    items.forEach(function (item, index) {
      const fragment = template.content.cloneNode(true);
      fragment.querySelectorAll("*").forEach(function (node) {
        node.setAttribute("data-repeat-clone", String(index));
      });
      host.appendChild(fragment);
    });
  });
}
function refresh(root) {
  applyBindings(root || document);
  applyConditions(root || document);
  expandRepeats(root || document);
}
function dispatchAction(name, element, event) {
  const handler = handlers[name];
  if (typeof handler === "function") {
    handler({ name: name, element: element, event: event, state: state });
  }
  document.dispatchEvent(new CustomEvent("mt:action", {
    detail: { name: name, element: element }
  }));
}
document.addEventListener("click", function (event) {
  const target = event.target.closest("[data-action]");
  if (target && !target.hasAttribute("disabled")) {
    dispatchAction(target.getAttribute("data-action"), target, event);
  }
});
document.addEventListener("input", function (event) {
  const el = event.target;
  if (el instanceof HTMLInputElement && el.type === "range") {
    const min = parseFloat(el.min || "0");
    const max = parseFloat(el.max || "100");
    const value = parseFloat(el.value);
    const fill = max > min ? ((value - min) / (max - min)) * 100 : 0;
    el.style.setProperty("--mt-slider-fill", fill + "%");
    const output = document.querySelector("[data-slider-output='" + el.id + "']");
    if (output) output.textContent = el.value;
  }
  if (el.hasAttribute && el.hasAttribute("data-bind")) {
    const path = el.getAttribute("data-bind");
    if (el instanceof HTMLInputElement && el.type === "checkbox") {
      assignPath(path, el.checked);
      el.setAttribute("aria-checked", String(el.checked));
    } else if (el instanceof HTMLInputElement && el.type === "range") {
      assignPath(path, parseFloat(el.value));
    } else {
      assignPath(path, el.value);
    }
    applyConditions(document);
  }
});
document.querySelectorAll("input[data-indeterminate='true']").forEach(function (el) {
  el.indeterminate = true;
});
document.querySelectorAll("[data-dialog-open]").forEach(function (trigger) {
  trigger.addEventListener("click", function () {
    const dialog = document.getElementById(trigger.getAttribute("data-dialog-open"));
    if (dialog && typeof dialog.showModal === "function") dialog.showModal();
    else if (dialog) dialog.setAttribute("open", "");
  });
});
document.querySelectorAll("[data-dialog-close]").forEach(function (button) {
  button.addEventListener("click", function () {
    const dialog = document.getElementById(button.getAttribute("data-dialog-close"));
    if (dialog && typeof dialog.close === "function") dialog.close();
    else if (dialog) dialog.removeAttribute("open");
  });
});
document.querySelectorAll("dialog.mt-dialog").forEach(function (dialog) {
  dialog.addEventListener("click", function (event) {
    const rect = dialog.getBoundingClientRect();
    const inside = event.clientX >= rect.left && event.clientX <= rect.right &&
      event.clientY >= rect.top && event.clientY <= rect.bottom;
    if (!inside && typeof dialog.close === "function") dialog.close();
  });
});
function selectTab(tablist, tab, focus) {
  const tabs = Array.from(tablist.querySelectorAll("[role='tab']"));
  tabs.forEach(function (candidate) {
    const selected = candidate === tab;
    candidate.setAttribute("aria-selected", String(selected));
    candidate.tabIndex = selected ? 0 : -1;
    const panel = document.getElementById(candidate.getAttribute("aria-controls"));
    if (panel) panel.hidden = !selected;
  });
  if (focus) tab.focus();
}
document.querySelectorAll("[role='tablist']").forEach(function (tablist) {
  const tabs = Array.from(tablist.querySelectorAll("[role='tab']"));
  tabs.forEach(function (tab, index) {
    tab.addEventListener("click", function () { selectTab(tablist, tab, false); });
    tab.addEventListener("keydown", function (event) {
      let next = null;
      if (event.key === "ArrowRight") next = tabs[(index + 1) % tabs.length];
      if (event.key === "ArrowLeft") next = tabs[(index - 1 + tabs.length) % tabs.length];
      if (event.key === "Home") next = tabs[0];
      if (event.key === "End") next = tabs[tabs.length - 1];
      if (next) {
        event.preventDefault();
        selectTab(tablist, next, true);
      }
    });
  });
});
document.querySelectorAll("[data-theme-toggle]").forEach(function (toggle) {
  toggle.addEventListener("click", function () {
    const root = document.documentElement;
    const dark = root.getAttribute("data-theme") === "dark";
    root.setAttribute("data-theme", dark ? "light" : "dark");
    try { localStorage.setItem("mt-theme", dark ? "light" : "dark"); } catch (error) {}
  });
});
try {
  const savedTheme = localStorage.getItem("mt-theme");
  if (savedTheme) document.documentElement.setAttribute("data-theme", savedTheme);
} catch (error) {}
window.__MT__ = { state: state, handlers: handlers, refresh: refresh, dispatchAction: dispatchAction };
refresh(document);"""

    /**
     * Complete app.js for a document, prefixed with the action and binding
     * inventory as data so hosts can discover the contract at runtime.
     */
    public fun script(document: MtDocument): String {
        val actions = sortedSetOf<String>()
        val bindings = sortedSetOf<String>()

        fun visit(node: dev.rotalex.lutter.model.multitarget.MtNode) {
            val action = HtmlValues.string(node, "onClick")
            if (action.isNotEmpty()) actions += action
            bindings += HtmlLayout.collectBindings(node)
            node.children.forEach(::visit)
        }
        document.screens.forEach { visit(it.root) }
        document.components.forEach { visit(it.root) }
        val out = StringBuilder()
        out.append("window.__MT_ACTIONS__ = [")
        out.append(actions.joinToString(", ") { "'" + HtmlEscaping.jsString(it) + "'" })
        out.append("];\n")
        out.append("window.__MT_BINDINGS__ = [")
        out.append(bindings.joinToString(", ") { "'" + HtmlEscaping.jsString(it) + "'" })
        out.append("];\n")
        out.append(scriptBody).append("\n")
        return out.toString()
    }

    /** Every action name a document declares, sorted. */
    public fun actions(document: MtDocument): List<String> {
        val actions = sortedSetOf<String>()

        fun visit(node: dev.rotalex.lutter.model.multitarget.MtNode) {
            val action = HtmlValues.string(node, "onClick")
            if (action.isNotEmpty()) actions += action
            node.children.forEach(::visit)
        }
        document.screens.forEach { visit(it.root) }
        document.components.forEach { visit(it.root) }
        return actions.toList()
    }

    /** Every binding path a document declares, sorted. */
    public fun bindings(document: MtDocument): List<String> {
        val bindings = sortedSetOf<String>()
        document.screens.forEach { bindings += HtmlLayout.collectBindings(it.root) }
        document.components.forEach { bindings += HtmlLayout.collectBindings(it.root) }
        return bindings.toList()
    }
}
