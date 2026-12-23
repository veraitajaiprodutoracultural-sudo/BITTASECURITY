from pathlib import Path
from reportlab.lib import colors
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.lib.enums import TA_LEFT
from reportlab.platypus import SimpleDocTemplate, Paragraph, Spacer, KeepTogether
from reportlab.lib.pagesizes import A4
from xml.sax.saxutils import escape
import json
root=Path(__file__).resolve().parents[1]
assets=root/'app/src/main/assets'
items=json.loads((assets/'knowledge.json').read_text(encoding='utf-8'))
styles=getSampleStyleSheet()
styles.add(ParagraphStyle(name='BittaTitle',fontName='Helvetica-Bold',fontSize=25,leading=30,textColor=colors.HexColor('#10194A'),spaceAfter=12))
styles.add(ParagraphStyle(name='BittaHeading',fontName='Helvetica-Bold',fontSize=14,leading=18,textColor=colors.HexColor('#5443D7'),spaceAfter=6))
styles.add(ParagraphStyle(name='BittaBody',fontName='Helvetica',fontSize=11.5,leading=16,textColor=colors.HexColor('#172044'),spaceAfter=4))
styles.add(ParagraphStyle(name='BittaSource',fontName='Helvetica',fontSize=8,leading=10,textColor=colors.HexColor('#657092'),spaceAfter=4,wordWrap='CJK'))
doc=SimpleDocTemplate(str(assets/'guide.pdf'),pagesize=A4,rightMargin=42,leftMargin=42,topMargin=42,bottomMargin=42,title='BITTASecurity | Guia Android',author='BITTASecurity')
story=[Paragraph('BITTASecurity',styles['BittaTitle']),Paragraph('Guia de desempenho e segurança no Android',styles['BittaHeading']),Paragraph('Base inicial do assistente local. Dicas práticas para cuidar do aparelho, sem promessas de proteção absoluta. Os menus variam por fabricante. As orientações são uma síntese de documentação oficial, não um diagnóstico automatizado.',styles['BittaBody']),Spacer(1,12)]
for x in items:
 story.append(KeepTogether([Paragraph(escape(x['q']),styles['BittaHeading']),Paragraph(escape(x['a']),styles['BittaBody']),*([Paragraph('Fonte: '+escape(x['s']),styles['BittaSource'])] if x['s'] else []),Spacer(1,12)]))
def footer(c,d):
 c.setStrokeColor(colors.HexColor('#00C9E6'));c.line(42,31,A4[0]-42,31);c.setFont('Helvetica',9);c.setFillColor(colors.HexColor('#657092'));c.drawString(42,17,'BITTASecurity  |  Guia local');c.drawRightString(A4[0]-42,17,str(d.page))
doc.build(story,onFirstPage=footer,onLaterPages=footer)
