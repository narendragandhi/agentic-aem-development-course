"""Generate AEM runtime workflow models (/var/workflow/models/<id>) from the
design-time models under /conf/.../workflow/models/<id>/jcr:content/flow.

Runtime shape (verified against /var/workflow/models/dam/adddamsize on AEM SDK 2026.7):
  <id>                      cq:WorkflowModel  (title, description, sling:resourceType)
    metaData                nt:unstructured
    nodes/<nodeN>           cq:WorkflowNode   (type, title, description)
      metaData              nt:unstructured   (PROCESS, PROCESS_AUTO_ADVANCE, ...)
    transitions/<a>#<b>     cq:WorkflowTransition (from, to, rule)
      metaData              nt:unstructured
"""
import os, re, sys
import xml.etree.ElementTree as ET
from xml.sax.saxutils import escape

NS = {
    'jcr': 'http://www.jcp.org/jcr/1.0',
    'cq': 'http://www.day.com/jcr/cq/1.0',
    'nt': 'http://www.jcp.org/jcr/nt/1.0',
    'sling': 'http://sling.apache.org/jcr/sling/1.0',
}
for p, u in NS.items():
    ET.register_namespace(p, u)

def q(prefix, name):
    return '{%s}%s' % (NS[prefix], name)

def attr_value(v):
    """Escape a value for a FileVault docview attribute."""
    if v[:1] in ('{', '['):
        v = '\\' + v
    return escape(v, {'"': '&quot;'})

def collect_branch_conditions(node_el):
    """OR_SPLIT design nodes keep their conditions under metaData/branches/<branchN>.
    Runtime transitions carry the condition itself in @rule, not the branch id."""
    out = {}
    meta = node_el.find('metaData')
    if meta is None:
        return out
    branches = meta.find('branches')
    if branches is None:
        return out
    for b in list(branches):
        tag = b.tag.split('}')[-1]
        cond = b.get('condition')
        if cond:
            out[tag] = cond
    return out

def generate(design_path, model_id, out_root):
    tree = ET.parse(design_path)
    root = tree.getroot()
    content = root.find(q('jcr', 'content'))
    title = content.get(q('jcr', 'title'), model_id)
    description = content.get(q('jcr', 'description'), '')
    flow = content.find('flow')
    if flow is None:
        raise SystemExit('no <flow> in ' + design_path)

    nodes, conditions = [], {}
    transitions_el = None
    for child in list(flow):
        tag = child.tag.split('}')[-1]
        if tag == 'transitions':
            transitions_el = child
            continue
        meta = child.find('metaData')
        props = {}
        if meta is not None:
            for k, v in meta.attrib.items():
                if k == q('jcr', 'primaryType'):
                    continue
                props[k.split('}')[-1] if '}' in k else k] = v
        nodes.append({
            'name': tag,
            'type': child.get('type', 'PROCESS'),
            'title': child.get(q('jcr', 'title'), ''),
            'description': child.get('description', ''),
            'meta': props,
        })
        conditions[tag] = collect_branch_conditions(child)

    transitions = []
    if transitions_el is not None:
        for t in list(transitions_el):
            frm, to = t.get('from'), t.get('to')
            rule = t.get('rule', '') or ''
            if rule and rule in conditions.get(frm, {}):
                rule = conditions[frm][rule]
            transitions.append((frm, to, rule))

    lines = []
    lines.append('<?xml version="1.0" encoding="UTF-8"?>')
    lines.append('<!--')
    lines.append('    GENERATED runtime model - do not hand-edit.')
    lines.append('    Source: /conf/global/settings/workflow/models/%s' % model_id)
    lines.append('    Regenerate with scripts/generate-runtime-models.py after changing the design model.')
    lines.append('-->')
    lines.append('<jcr:root xmlns:sling="http://sling.apache.org/jcr/sling/1.0"')
    lines.append('          xmlns:cq="http://www.day.com/jcr/cq/1.0"')
    lines.append('          xmlns:jcr="http://www.jcp.org/jcr/1.0"')
    lines.append('          xmlns:nt="http://www.jcp.org/jcr/nt/1.0"')
    lines.append('    jcr:primaryType="cq:WorkflowModel"')
    lines.append('    sling:resourceType="cq/workflow/components/model"')
    lines.append('    title="%s"' % attr_value(title))
    lines.append('    description="%s">' % attr_value(description))
    lines.append('    <metaData jcr:primaryType="nt:unstructured"/>')
    lines.append('    <nodes jcr:primaryType="nt:unstructured">')
    for n in nodes:
        lines.append('        <%s' % n['name'])
        lines.append('            jcr:primaryType="cq:WorkflowNode"')
        lines.append('            type="%s"' % attr_value(n['type']))
        lines.append('            title="%s"' % attr_value(n['title']))
        lines.append('            description="%s">' % attr_value(n['description']))
        if n['meta']:
            lines.append('            <metaData')
            lines.append('                jcr:primaryType="nt:unstructured"')
            items = list(n['meta'].items())
            for i, (k, v) in enumerate(items):
                end = '/>' if i == len(items) - 1 else ''
                lines.append('                %s="%s"%s' % (k, attr_value(v), end))
        else:
            lines.append('            <metaData jcr:primaryType="nt:unstructured"/>')
        lines.append('        </%s>' % n['name'])
    lines.append('    </nodes>')
    lines.append('    <transitions jcr:primaryType="nt:unstructured">')
    for frm, to, rule in transitions:
        lines.append('        <%s_x0023_%s' % (frm, to))
        lines.append('            jcr:primaryType="cq:WorkflowTransition"')
        lines.append('            from="%s"' % attr_value(frm))
        lines.append('            to="%s"' % attr_value(to))
        lines.append('            rule="%s">' % attr_value(rule))
        lines.append('            <metaData jcr:primaryType="nt:unstructured"/>')
        lines.append('        </%s_x0023_%s>' % (frm, to))
    lines.append('    </transitions>')
    lines.append('</jcr:root>')

    out_dir = os.path.join(out_root, model_id)
    os.makedirs(out_dir, exist_ok=True)
    with open(os.path.join(out_dir, '.content.xml'), 'w') as fh:
        fh.write('\n'.join(lines) + '\n')
    return len(nodes), len(transitions)

if __name__ == '__main__':
    design_root = 'ui.content/src/main/content/jcr_root/conf/global/settings/workflow/models'
    out_root = 'ui.content/src/main/content/jcr_root/var/workflow/models'
    for model_id in sorted(os.listdir(design_root)):
        d = os.path.join(design_root, model_id, '.content.xml')
        if os.path.isfile(d):
            n, t = generate(d, model_id, out_root)
            print('%-26s %2d nodes  %2d transitions' % (model_id, n, t))
