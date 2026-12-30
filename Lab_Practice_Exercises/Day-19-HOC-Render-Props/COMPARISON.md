| Pattern | What it is | Use when | Drawback |
|---|---|---|---|
| Normal component | Takes props, returns UI | Most cases | Logic is not shared by itself |
| Higher Order Component | Function that wraps a component | Same behaviour on many components | Wrapper nesting, prop name clashes |
| Render props | Component calls a function prop to draw | Caller decides the UI | Deeply nested JSX |

Today custom hooks are usually preferred for sharing logic.
