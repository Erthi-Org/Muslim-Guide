#!/usr/bin/env python3
"""Fail closed on source, content, locale and privacy regressions; no device claims."""
from pathlib import Path
from datetime import date
from graphlib import TopologicalSorter
from lesson_metadata import lesson_metadata
import hashlib,json,re,xml.etree.ElementTree as ET
r=Path(__file__).resolve().parents[1]
base=ET.parse(r/'app/src/main/res/values/strings.xml').getroot()
strings={x.attrib['name']:x.text or '' for x in base}
for folder in ['values','values-en','values-fr','values-tr','values-ur','values-in','values-de','values-es']:
 entries = ET.parse(r/'app/src/main/res'/folder/'strings.xml').getroot()
 t={x.attrib['name']:x.text or '' for x in entries}
 assert len(t) == len(entries), f'Duplicate resource keys: {folder}'
 assert t.keys()==strings.keys(),f'Locale keys differ: {folder}'
 for k,v in t.items():
  assert v.strip(),(folder,k)
  assert sorted(re.findall(r'%\d+\$[ds]',v))==sorted(re.findall(r'%\d+\$[ds]',strings[k])),(folder,k)
plural_names = {'unit_activities', 'unit_verses', 'goal_progress'}
for folder in ['values','values-en','values-fr','values-tr','values-ur','values-in','values-de','values-es']:
 plurals = ET.parse(r/'app/src/main/res'/folder/'plurals.xml').getroot().findall('plurals')
 assert len(plurals) == len(plural_names) and {x.attrib['name'] for x in plurals} == plural_names
 for plural in plurals:
  categories = {item.attrib['quantity'] for item in plural}
  assert len(categories) == len(plural) and 'other' in categories
  if folder == 'values':
   assert categories == {'zero', 'one', 'two', 'few', 'many', 'other'}
  if folder in {'values-es', 'values-fr'}:
   assert {'one', 'many', 'other'} <= categories, (folder, plural.attrib['name'])
  for item in plural:
   value = item.text or ''
   tokens = sorted(re.findall(r'%\d+\$[ds]', value))
   assert value.strip(), (folder, plural.attrib['name'])
   if plural.attrib['name'] == 'goal_progress':
    assert tokens == ['%1$d', '%2$d'], (folder, tokens)
   else:
    assert tokens in ([], ['%1$d']), (folder, tokens)
manifest=ET.parse(r/'app/src/main/AndroidManifest.xml').getroot()
assert not manifest.findall('uses-permission'),'No network, recording, location or broad storage permissions allowed in foundation'
a=manifest.find('application');ns='{http://schemas.android.com/apk/res/android}'
assert a.get(ns+'allowBackup')=='false' and a.get(ns+'supportsRtl')=='true'
assert a.get(ns+'fullBackupContent') == 'false'
assert a.get(ns+'dataExtractionRules') == '@xml/data_extraction_rules'
rules = ET.parse(r/'app/src/main/res/xml/data_extraction_rules.xml').getroot()
for mode in ('cloud-backup', 'device-transfer'):
 required = {'root', 'file', 'database', 'sharedpref', 'external', 'device_root',
             'device_file', 'device_database', 'device_sharedpref'}
 assert {entry.attrib['domain'] for entry in rules.findall(f'{mode}/exclude')
         if entry.attrib['path'] == '.'} == required, mode
assert 'admin@erthi.org' in (r/'PRIVACY.md').read_text()
for f in r.rglob('*'):
 if '.git' in f.parts or 'build' in f.parts or not f.is_file():continue
 assert f.suffix not in {'.jks','.keystore','.p12','.pfx'},f
 if f.suffix in {'.kt','.xml','.yml','.json','.md','.properties'}:
  assert '-----BEGIN PRIVATE KEY-----' not in f.read_text(),f
registry=json.loads((r/'docs/CONTENT_REGISTRY.json').read_text())
registered = [entry['path'] for entry in registry['entries']]
assert len(set(registered)) == len(registered), 'Duplicate content registrations'
assets_prefix = 'app/src/main/assets/'
source_assets = {
    path.relative_to(r).as_posix()
    for path in (r / assets_prefix).rglob('*') if path.is_file()
}
assert source_assets == {path for path in registered if path.startswith(assets_prefix)}, 'Unregistered Android assets'
for e in registry['entries']:
 assert all(e.get(k) for k in ['source','license','version','sha256','review_status'])
 assert hashlib.sha256((r/e['path']).read_bytes()).hexdigest() == e['sha256']
 assert e['review_status'] in ['pending','approved']
 assert date.fromisoformat(e['last_content_change']).isoformat() == e['last_content_change']
if (r/'docs/upstream/IMPORT_MANIFEST.json').exists():
 imp=json.loads((r/'docs/upstream/IMPORT_MANIFEST.json').read_text())
 assert hashlib.sha256((r/'docs/upstream'/imp['archive']).read_bytes()).hexdigest()==imp['archive_sha256']
 for e in imp['files']:
  assert hashlib.sha256((r/e['destination_path']).read_bytes()).hexdigest()==e['sha256'],e['destination_path']
 corpus=(r/'app/src/main/assets/quran/uthmani-v1.1.txt').read_bytes()
 assert hashlib.sha256(corpus).hexdigest()=='6933e133dd56db778c801bf738848454e43648105a151e8d84d86a7cae39ec5f'
 records=[line for line in corpus.decode().splitlines() if line and not line.startswith('#')]
 assert len(records)==6236
 assert len(set(x.split('|')[0] for x in records))==114
 assert b'CHANGING IT IS NOT ALLOWED' in corpus
 assert 'Copyright (c) 2026 NEXVARY' in (r/'docs/upstream/HIFZAI-MIT.txt').read_text()
 print('Source archive, migrated file digests, 6236 canonical records and license notices: PASS')
print('Eight locale sets, format arguments, privacy manifest, content registry and credential guards: PASS')

activities = json.loads((r/'app/src/main/assets/learning-activities.json').read_text())
module_id_list = re.findall(r'LearningModule\("([^"]+)"', (r/'app/src/main/java/org/erthi/guide/GuideCurriculum.kt').read_text())
module_ids = set(module_id_list)
assert len(module_id_list) == len(module_ids) == 11
assert set(activities) == module_ids
assert all(len(rows) == 2 and all(len(row) == 4 and all(isinstance(x, str) and x.strip() for x in row) for row in rows) for rows in activities.values())
print("Offline activities: two bilingual entries per module")

assets = r / 'app/src/main/assets'
catalog = json.loads((assets / 'lesson-paths.json').read_text())
assert catalog['schema'] == 1
assert set(catalog['modules']) == module_ids
records = [
    line.split('|', 2) for line in
    (assets / 'quran/dua-uthmani-1.1.txt').read_text().splitlines()
    if line and line[0].isdigit()
]
verses = {f'{surah}:{ayah}' for surah, ayah, text in records if text}
assert len(verses) == len(records) == 16
assessment_catalog = json.loads((assets / 'lesson-assessments.json').read_text())
assert assessment_catalog['schema'] == 1
assessment_ids = set()
for entry in assessment_catalog['entries']:
 kind = entry['type']
 assert kind in {'Choice', 'TrueFalse', 'Matching', 'Ordering'}
 assert entry['id'] not in assessment_ids
 assessment_ids.add(entry['id'])
 assert entry['scholarlyReview'] == entry['languageReview'] == entry['rightsReview'] == 'approved'
 assert all(isinstance(entry[field], str) and entry[field].strip()
            for field in ('source', 'license', 'reviewReference'))
 assert {'ar', 'en'} <= entry['content'].keys()
 correct = entry['correctAnswers']
 assert len(set(correct)) == len(correct)
 canonical_options = None
 for translation in entry['content'].values():
  assert translation['prompt'].strip()
  if 'feedback' in translation:
   feedback = translation['feedback']
   assert feedback.keys() == {'correct', 'incorrect'}
   assert all(isinstance(text, str) and text.strip() for text in feedback.values())
  options = translation['options']
  assert 2 <= len(options) <= 10 and all(key.strip() and value.strip() for key, value in options.items())
  if canonical_options is None:
   canonical_options = options.keys()
  assert canonical_options == options.keys()
  assert set(correct) <= options.keys()
  if kind == 'TrueFalse':
   assert set(options) == {'true', 'false'}
  if kind == 'Matching':
   matching = translation['matchingPrompts']
   assert 2 <= len(matching) == len(correct) <= len(options)
   assert all(value.strip() for value in matching)
  else:
   assert not translation.get('matchingPrompts')
   assert len(correct) == (len(options) if kind == 'Ordering' else 1)
all_references = []
linked_assessments = set()
for module_id, steps in catalog['modules'].items():
    assert len(steps) > 1, module_id
    ids = [step['id'] for step in steps]
    assert len(ids) == len(set(ids)), module_id
    assert {step['id'] for step in steps if step['type'] == 'activity'} == {
        f'{module_id}:{index}' for index in range(len(activities[module_id]))
    }, module_id
    for index, step in enumerate(steps):
        assert step['type'] in {'activity', 'reading', 'assessment'}, step
        if step['type'] == 'reading':
            references = step['references']
            assert references and step['id'] == f"{module_id}:read:{references[0]}", step
            all_references.extend(references)
        if step['type'] == 'assessment':
            assert step['id'].startswith(f'{module_id}:quiz:')
            assert step['id'] in assessment_ids and step['id'] not in linked_assessments
            assert set(step['prerequisites']) <= set(ids[:index])
            assert len(set(step['prerequisites'])) == len(step['prerequisites'])
            linked_assessments.add(step['id'])
assert linked_assessments == assessment_ids
assert set(all_references) == verses and len(all_references) == len(verses)
print('Lesson schema, stable activity IDs and exact Quran reference coverage: PASS')

curriculum_path = r / 'docs/review/curriculum.json'
curriculum = json.loads(curriculum_path.read_text())
assert curriculum['schema'] == 1
assert [unit['id'] for unit in curriculum['units']] == module_id_list
assert all((r / path).is_file() for path in curriculum['sources'].values())
review_tracks = {'scholarly', 'linguistic', 'rights', 'accessibility', 'childSuitability'}
prerequisite_graph = {}
for unit in curriculum['units']:
    module_id = unit['id']
    assert unit['existingLessonSteps'] == [step['id'] for step in catalog['modules'][module_id]]
    prerequisites = unit['suggestedPrerequisites']
    assert len(set(prerequisites)) == len(prerequisites), module_id
    assert set(prerequisites) <= module_ids - {module_id}, module_id
    prerequisite_graph[module_id] = prerequisites
    assert unit['ageProposal'].strip() and unit['levelProposal'].strip(), module_id
    for field in ('title', 'introduction', 'objective', 'reviewActivity'):
        assert unit[field].keys() == {'ar', 'en'} and all(text.strip() for text in unit[field].values())
    assert unit['review'].keys() == review_tracks
    assert all(status == 'pending' for status in unit['review'].values())
    assert unit['topicIntake'] and all(
        item['titleAr'].strip() and item['state'] == 'source-and-rights-needed' for item in unit['topicIntake']
    )
assert set(TopologicalSorter(prerequisite_graph).static_order()) == module_ids
print('Draft curriculum: ordered coverage of all 11 modules and existing lesson steps')
metadata = lesson_metadata(r)['lessons']
assert [record['id'] for record in metadata] == [
    step['id'] for steps in catalog['modules'].values() for step in steps
]
print('Reviewer lesson metadata covers stable IDs, locale, objectives and provenance')


pack_registry = json.loads((assets / 'approved-content-packs.json').read_text())
assert pack_registry['schema'] == 1
assert set(pack_registry) == {'schema', 'packs'}
pack_ids = set()
pack_digests = set()
for approval in pack_registry['packs']:
    assert set(approval) == {'id', 'version', 'sha256'}
    assert re.fullmatch(r'[a-z0-9][a-z0-9-]{0,47}', approval['id'])
    assert type(approval['version']) is int and approval['version'] > 0
    assert re.fullmatch(r'[0-9a-f]{64}', approval['sha256'])
    identifier = (approval['id'], approval['version'])
    assert identifier not in pack_ids and approval['sha256'] not in pack_digests
    pack_ids.add(identifier)
    pack_digests.add(approval['sha256'])
print('Offline pack approval registry: PASS')

matrix = (r / 'docs/FEATURE_PARITY.md').read_text()
requirements = re.findall(r'^\| (MG-\d{3}) \| [^|]+ \| [^|]+ \| (\w+) \|', matrix, re.MULTILINE)
assert [key for key, _ in requirements] == [f'MG-{index:03d}' for index in range(1, 90)]
assert all(status in {'Blocked', 'Missing', 'Partial', 'Implemented', 'Verified'} for _, status in requirements)
verified = sum(status == 'Verified' for _, status in requirements)
assert f'**{verified}/89 ({100 * verified / 89:.1f}%)**' in matrix
print(f'Requirements matrix: {verified} Verified of 89 tracked')
